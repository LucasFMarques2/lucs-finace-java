package br.com.lucksFinance.lucksFinance.service;

import br.com.lucksFinance.lucksFinance.TestData;
import br.com.lucksFinance.lucksFinance.mappers.BalanceMapper;
import br.com.lucksFinance.lucksFinance.model.dtos.BalanceDTO.BalancePatchDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.BalanceDTO.BalanceRequestDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.BalanceDTO.BalanceResponseDTO;
import br.com.lucksFinance.lucksFinance.model.entities.BalanceEntity;
import br.com.lucksFinance.lucksFinance.model.entities.UserEntity;
import br.com.lucksFinance.lucksFinance.model.repo.BalanceRepository;
import br.com.lucksFinance.lucksFinance.model.repo.UserReposytory;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BalanceServiceTest {

    @Mock
    private BalanceRepository balanceRepository;
    @Mock
    private BalanceMapper balanceMapper;
    @Mock
    private UserReposytory userReposytory;

    @InjectMocks
    private BalanceService balanceService;

    private static final Integer USER_ID = 1;
    private static final LocalDate DAY = LocalDate.of(2026, 12, 5);

    @Test
    @DisplayName("lista só os pagamentos do usuário")
    void listsUserBalances() {
        List<BalanceEntity> entities = List.of(TestData.balance(1, "4200.00", DAY));
        List<BalanceResponseDTO> response = List.of(new BalanceResponseDTO(1, new BigDecimal("4200.00"), DAY));
        when(balanceRepository.findByUserId(USER_ID)).thenReturn(entities);
        when(balanceMapper.toResponseList(entities)).thenReturn(response);

        assertThat(balanceService.getAllBalance(USER_ID)).isEqualTo(response);
    }

    @Test
    @DisplayName("pagamento de outro usuário (ou inexistente) dá 404")
    void getByIdNotFound() {
        when(balanceRepository.findByIdAndUserId(99, USER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> balanceService.getBalanceById(99, USER_ID))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    @DisplayName("cria o pagamento ligado ao usuário logado")
    void createsBalanceForUser() {
        BalanceRequestDTO dto = new BalanceRequestDTO(null, new BigDecimal("4200.00"), DAY);
        BalanceEntity entity = TestData.balance("4200.00", DAY);
        UserEntity user = TestData.user(USER_ID);
        BalanceResponseDTO response = new BalanceResponseDTO(1, new BigDecimal("4200.00"), DAY);

        when(balanceMapper.toEntity(dto)).thenReturn(entity);
        when(userReposytory.findById(USER_ID)).thenReturn(Optional.of(user));
        when(balanceRepository.save(entity)).thenReturn(entity);
        when(balanceMapper.toResponse(entity)).thenReturn(response);

        BalanceResponseDTO result = balanceService.postBalance(dto, USER_ID);

        assertThat(entity.getUser()).isSameAs(user);
        assertThat(result).isEqualTo(response);
    }

    @Test
    @DisplayName("não salva se o usuário não existe")
    void createWithoutUser() {
        BalanceRequestDTO dto = new BalanceRequestDTO(null, new BigDecimal("4200.00"), DAY);
        when(balanceMapper.toEntity(dto)).thenReturn(TestData.balance("4200.00", DAY));
        when(userReposytory.findById(USER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> balanceService.postBalance(dto, USER_ID))
                .isInstanceOf(EntityNotFoundException.class);

        verify(balanceRepository, never()).save(any());
    }

    @Test
    @DisplayName("PATCH aplica só os campos enviados no pagamento do usuário")
    void patchesBalance() {
        BalanceEntity entity = TestData.balance(3, "1500.00", DAY);
        BalancePatchDTO dto = new BalancePatchDTO(new BigDecimal("1520.00"), null);

        when(balanceRepository.findByIdAndUserId(3, USER_ID)).thenReturn(Optional.of(entity));
        when(userReposytory.findById(USER_ID)).thenReturn(Optional.of(TestData.user(USER_ID)));

        balanceService.patchBalance(3, dto, USER_ID);

        verify(balanceMapper).patchBalance(dto, entity);
    }

    @Test
    @DisplayName("excluir pagamento de outro usuário não apaga nada")
    void deleteNotFound() {
        when(balanceRepository.findByIdAndUserId(3, USER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> balanceService.deleteBalance(3, USER_ID))
                .isInstanceOf(EntityNotFoundException.class);

        verify(balanceRepository, never()).delete(any());
    }

    @Test
    @DisplayName("excluir apaga o pagamento do usuário")
    void deletes() {
        BalanceEntity entity = TestData.balance(3, "1500.00", DAY);
        when(balanceRepository.findByIdAndUserId(3, USER_ID)).thenReturn(Optional.of(entity));

        balanceService.deleteBalance(3, USER_ID);

        verify(balanceRepository).delete(entity);
    }
}
