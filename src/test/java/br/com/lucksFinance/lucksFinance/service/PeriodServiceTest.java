package br.com.lucksFinance.lucksFinance.service;

import br.com.lucksFinance.lucksFinance.TestData;
import br.com.lucksFinance.lucksFinance.infra.exception.BusinessException;
import br.com.lucksFinance.lucksFinance.mappers.BalanceMapper;
import br.com.lucksFinance.lucksFinance.mappers.InvoiceMapper;
import br.com.lucksFinance.lucksFinance.mappers.PeriodMapper;
import br.com.lucksFinance.lucksFinance.model.dtos.periodDTO.PeriodRequestDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.periodDTO.PeriodResponseDTO;
import br.com.lucksFinance.lucksFinance.model.entities.PeriodEntity;
import br.com.lucksFinance.lucksFinance.model.entities.UserEntity;
import br.com.lucksFinance.lucksFinance.model.repo.BalanceRepository;
import br.com.lucksFinance.lucksFinance.model.repo.InvoiceRepository;
import br.com.lucksFinance.lucksFinance.model.repo.PeriodRepository;
import br.com.lucksFinance.lucksFinance.model.repo.UserReposytory;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static br.com.lucksFinance.lucksFinance.TestData.balance;
import static br.com.lucksFinance.lucksFinance.TestData.invoice;
import static br.com.lucksFinance.lucksFinance.TestData.period;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PeriodServiceTest {

    @Mock
    private PeriodRepository periodRepository;
    @Mock
    private PeriodMapper periodMapper;
    @Mock
    private InvoiceRepository invoiceRepository;
    @Mock
    private InvoiceMapper invoiceMapper;
    @Mock
    private BalanceRepository balanceRepository;
    @Mock
    private BalanceMapper balanceMapper;
    @Mock
    private UserReposytory userReposytory;

    @InjectMocks
    private PeriodService periodService;

    private static final Integer USER_ID = 1;

    @Nested
    @DisplayName("validação ao criar")
    class Validation {

        @Test
        @DisplayName("dia inicial maior que o final é recusado")
        void startAfterEnd() {
            PeriodRequestDTO dto = new PeriodRequestDTO(2026, 11, 20, 5, null);

            assertThatThrownBy(() -> periodService.newPeriod(dto, USER_ID))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("dia inicial");

            verify(periodRepository, never()).save(any());
        }

        @Test
        @DisplayName("dia que não existe no mês é recusado (31 de novembro)")
        void dayOutsideMonth() {
            PeriodRequestDTO dto = new PeriodRequestDTO(2026, 11, 1, 31, null);

            assertThatThrownBy(() -> periodService.newPeriod(dto, USER_ID))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("30 dias");

            verify(periodRepository, never()).save(any());
        }

        @Test
        @DisplayName("fevereiro de 2027 só tem 28 dias")
        void february() {
            PeriodRequestDTO dto = new PeriodRequestDTO(2027, 2, 1, 29, null);

            assertThatThrownBy(() -> periodService.newPeriod(dto, USER_ID))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("28 dias");
        }

        @Test
        @DisplayName("período que se sobrepõe a outro é recusado")
        void overlap() {
            PeriodRequestDTO dto = new PeriodRequestDTO(2026, 11, 10, 16, null);
            when(periodRepository.findByUserId(USER_ID)).thenReturn(List.of(period(1, 2026, 11, 1, 12)));

            assertThatThrownBy(() -> periodService.newPeriod(dto, USER_ID))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("sobrepõe");

            verify(periodRepository, never()).save(any());
        }
    }

    @Test
    @DisplayName("cria o período, liga ao usuário e devolve as faturas e pagamentos do intervalo")
    void createsPeriod() {
        PeriodRequestDTO dto = new PeriodRequestDTO(2026, 11, 2, 13, null);
        PeriodEntity entity = period(null, 2026, 11, 2, 13);
        UserEntity user = TestData.user(USER_ID);
        LocalDate start = LocalDate.of(2026, 11, 2);
        LocalDate end = LocalDate.of(2026, 11, 13);

        when(periodMapper.toEntity(dto)).thenReturn(entity);
        when(userReposytory.getReferenceById(USER_ID)).thenReturn(user);
        when(periodRepository.save(entity)).thenAnswer(call -> {
            ReflectionTestUtils.setField(entity, "id", 10);
            return entity;
        });
        when(invoiceRepository.findByUserIdAndDueDateBetweenOrderByDueDateAsc(USER_ID, start, end)).thenReturn(List.of(
                invoice("Internet", "120.00", LocalDate.of(2026, 11, 6), false)
        ));
        when(balanceRepository.findByUserIdAndDayOfPaymentBetweenOrderByDayOfPaymentAsc(USER_ID, start, end)).thenReturn(List.of(
                balance("4200.00", LocalDate.of(2026, 11, 5))
        ));

        PeriodResponseDTO response = periodService.newPeriod(dto, USER_ID);

        assertThat(entity.getUser()).isSameAs(user);
        assertThat(response.id()).isEqualTo(10);
        assertThat(response.startDate()).isEqualTo(start);
        assertThat(response.endDate()).isEqualTo(end);
        assertThat(response.summary().invoiceCount()).isEqualTo(1);
        assertThat(response.summary().invoiceTotal()).isEqualByComparingTo("120.00");
        assertThat(response.summary().totalIn()).isEqualByComparingTo("4200.00");
    }

    @Test
    @DisplayName("lista os períodos do mês e distribui as faturas pelo vencimento")
    void distributesInvoicesByDueDate() {
        PeriodEntity first = period(1, 2026, 11, 1, 14);
        PeriodEntity second = period(2, 2026, 11, 15, 30);
        LocalDate monthStart = LocalDate.of(2026, 11, 1);
        LocalDate monthEnd = LocalDate.of(2026, 11, 30);

        when(periodRepository.findByUserId(USER_ID)).thenReturn(List.of(second, first, period(3, 2026, 12, 1, 31)));
        when(invoiceRepository.findByUserIdAndDueDateBetweenOrderByDueDateAsc(USER_ID, monthStart, monthEnd)).thenReturn(List.of(
                invoice("Internet", "100.00", LocalDate.of(2026, 11, 6), false),
                invoice("Cartão", "50.00", LocalDate.of(2026, 11, 20), true)
        ));
        when(balanceRepository.findByUserIdAndDayOfPaymentBetweenOrderByDayOfPaymentAsc(USER_ID, monthStart, monthEnd)).thenReturn(List.of(
                balance("1000.00", LocalDate.of(2026, 11, 5))
        ));

        List<PeriodResponseDTO> periods = periodService.getPeriodsOfMonth(2026, 11, USER_ID);

        assertThat(periods).hasSize(2);

        // dia 6 -> primeiro período
        assertThat(periods.get(0).summary().invoiceCount()).isEqualTo(1);
        assertThat(periods.get(0).summary().invoiceTotal()).isEqualByComparingTo("100.00");
        assertThat(periods.get(0).summary().balanceTotal()).isEqualByComparingTo("1000.00");

        // dia 20 -> segundo período
        assertThat(periods.get(1).summary().invoiceCount()).isEqualTo(1);
        assertThat(periods.get(1).summary().invoiceTotal()).isEqualByComparingTo("50.00");
        assertThat(periods.get(1).summary().balanceCount()).isZero();
    }

    @Test
    @DisplayName("mês sem períodos não consulta faturas nem pagamentos")
    void noPeriodsNoQueries() {
        when(periodRepository.findByUserId(USER_ID)).thenReturn(List.of());

        assertThat(periodService.getPeriodsOfMonth(2026, 11, USER_ID)).isEmpty();
        verifyNoInteractions(invoiceRepository, balanceRepository);
    }

    @Test
    @DisplayName("ao editar, o próprio período não conta como sobreposição")
    void updateIgnoresItself() {
        PeriodEntity entity = period(5, 2026, 11, 1, 14);
        PeriodRequestDTO dto = new PeriodRequestDTO(2026, 11, 1, 10, null);

        when(periodRepository.findByIdAndUserId(5, USER_ID)).thenReturn(Optional.of(entity));
        when(periodRepository.findByUserId(USER_ID)).thenReturn(List.of(entity));

        periodService.putPeriod(5, dto, USER_ID);

        verify(periodMapper).updatePeriod(dto, entity);
    }

    @Test
    @DisplayName("período de outro usuário (ou inexistente) dá 404")
    void notFound() {
        when(periodRepository.findByIdAndUserId(99, USER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> periodService.getPeriodById(99, USER_ID))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Período não encontrado");
    }

    @Test
    @DisplayName("excluir apaga só o período")
    void deletesPeriod() {
        PeriodEntity entity = period(5, 2026, 11, 1, 14);
        when(periodRepository.findByIdAndUserId(5, USER_ID)).thenReturn(Optional.of(entity));

        periodService.deletePeriod(5, 2026, 11, USER_ID);

        verify(periodRepository).delete(entity);
        verifyNoInteractions(invoiceRepository, balanceRepository);
    }

    @Nested
    @DisplayName("período fixo")
    class Fixed {

        private PeriodEntity fixed(Integer id, int year, int month, int startDay, int endDay) {
            PeriodEntity entity = period(id, year, month, startDay, endDay);
            entity.setFixed(true);
            return entity;
        }

        private List<PeriodResponseDTO> month(int year, int month, PeriodEntity... all) {
            when(periodRepository.findByUserId(USER_ID)).thenReturn(List.of(all));
            return periodService.getPeriodsOfMonth(year, month, USER_ID);
        }

        @Test
        @DisplayName("aparece nos meses seguintes e termina no último dia de cada mês")
        void repeats() {
            PeriodResponseDTO february = month(2027, 2, fixed(1, 2026, 12, 20, 31)).get(0);

            assertThat(february.fixed()).isTrue();
            assertThat(february.month()).isEqualTo(2);
            assertThat(february.startDay()).isEqualTo(20);
            assertThat(february.endDay()).isEqualTo(28);
        }

        @Test
        @DisplayName("não aparece antes do mês em que começa nem depois de parar")
        void respectsLimits() {
            PeriodEntity entity = fixed(1, 2027, 1, 1, 19);
            entity.setRepeatUntil(LocalDate.of(2027, 3, 1));

            assertThat(month(2026, 12, entity)).isEmpty();
            assertThat(month(2027, 3, entity)).hasSize(1);
            assertThat(month(2027, 4, entity)).isEmpty();
        }

        @Test
        @DisplayName("o período próprio do mês vale no lugar do fixo")
        void ownPeriodWins() {
            List<PeriodResponseDTO> periods = month(2027, 2, fixed(1, 2027, 1, 1, 19), period(2, 2027, 2, 1, 10));

            assertThat(periods).extracting(PeriodResponseDTO::id).containsExactly(2);
        }

        @Test
        @DisplayName("editar num mês seguinte preserva os meses anteriores")
        void editKeepsPreviousMonths() {
            PeriodEntity entity = fixed(1, 2027, 1, 1, 19);
            PeriodRequestDTO dto = new PeriodRequestDTO(2027, 3, 1, 14, true);
            PeriodEntity next = period(null, 2027, 3, 1, 14);
            when(periodRepository.findByIdAndUserId(1, USER_ID)).thenReturn(Optional.of(entity));
            when(periodRepository.findByUserId(USER_ID)).thenReturn(List.of(entity));
            when(periodMapper.toEntity(dto)).thenReturn(next);
            when(periodRepository.save(next)).thenReturn(next);

            periodService.putPeriod(1, dto, USER_ID);

            assertThat(entity.getEndDay()).isEqualTo(19);
            assertThat(entity.getRepeatUntil()).isEqualTo(LocalDate.of(2027, 2, 1));
            assertThat(next.isFixed()).isTrue();
            assertThat(next.getRepeatUntil()).isNull();
        }

        @Test
        @DisplayName("excluir num mês seguinte só para a repetição")
        void deleteStopsRepetition() {
            PeriodEntity entity = fixed(1, 2027, 1, 1, 19);
            when(periodRepository.findByIdAndUserId(1, USER_ID)).thenReturn(Optional.of(entity));

            periodService.deletePeriod(1, 2027, 3, USER_ID);

            assertThat(entity.getRepeatUntil()).isEqualTo(LocalDate.of(2027, 2, 1));
            verify(periodRepository, never()).delete(any());
        }

        @Test
        @DisplayName("ao tornar fixo, os períodos iguais dos próximos meses são unificados")
        void absorbsEqualPeriods() {
            PeriodEntity january = period(1, 2027, 1, 20, 31);
            PeriodEntity february = period(2, 2027, 2, 20, 28);
            PeriodEntity march = period(3, 2027, 3, 20, 25);
            when(periodRepository.findByIdAndUserId(1, USER_ID)).thenReturn(Optional.of(january));
            when(periodRepository.findByUserId(USER_ID)).thenReturn(List.of(january, february, march));

            periodService.putPeriod(1, new PeriodRequestDTO(2027, 1, 20, 31, true), USER_ID);

            assertThat(january.isFixed()).isTrue();
            verify(periodRepository).deleteAll(List.of(february));
        }

        @Test
        @DisplayName("não pode se sobrepor a um fixo que começa depois")
        void overlapsLaterFixed() {
            when(periodRepository.findByUserId(USER_ID)).thenReturn(List.of(fixed(1, 2027, 6, 10, 20)));

            assertThatThrownBy(() -> periodService.newPeriod(new PeriodRequestDTO(2027, 1, 1, 15, true), USER_ID))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("06/2027");
        }
    }
}
