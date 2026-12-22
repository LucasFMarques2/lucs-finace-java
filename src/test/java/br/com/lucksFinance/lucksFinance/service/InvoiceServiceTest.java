package br.com.lucksFinance.lucksFinance.service;

import br.com.lucksFinance.lucksFinance.TestData;
import br.com.lucksFinance.lucksFinance.infra.exception.BusinessException;
import br.com.lucksFinance.lucksFinance.mappers.InvoiceMapper;
import br.com.lucksFinance.lucksFinance.model.dtos.inoivceDTO.InvoiceRequestDTO;
import br.com.lucksFinance.lucksFinance.model.entities.InvoiceEntity;
import br.com.lucksFinance.lucksFinance.model.repo.InvoiceRepository;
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
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InvoiceServiceTest {

    private static final Integer USER_ID = 1;
    private static final LocalDate FEB_START = LocalDate.of(2027, 2, 1);
    private static final LocalDate FEB_END = LocalDate.of(2027, 2, 28);

    @Mock
    private InvoiceRepository invoiceRepository;
    @Mock
    private InvoiceMapper invoiceMapper;
    @Mock
    private UserReposytory userReposytory;

    @InjectMocks
    private InvoiceService invoiceService;

    private final InvoiceRequestDTO internet = new InvoiceRequestDTO(
            null, "Internet", new BigDecimal("160.00"), LocalDate.of(2027, 2, 7), 0, true, false);

    private InvoiceEntity prepareCreate(boolean nameExistsInMonth) {
        InvoiceEntity entity = TestData.invoice("Internet", "160.00", internet.dueDate(), false);
        when(invoiceMapper.toEntity(internet)).thenReturn(entity);
        when(userReposytory.findById(USER_ID)).thenReturn(Optional.of(TestData.user(USER_ID)));
        when(invoiceRepository.existsByNameAndUserIdAndDueDateBetween("Internet", USER_ID, FEB_START, FEB_END))
                .thenReturn(nameExistsInMonth);
        return entity;
    }

    @Test
    @DisplayName("conta fixa pode repetir o nome em outro mês")
    void sameNameInAnotherMonth() {
        InvoiceEntity entity = prepareCreate(false);

        invoiceService.postInvoice(internet, USER_ID);

        verify(invoiceRepository).save(entity);
    }

    @Test
    @DisplayName("nome repetido no mesmo mês é recusado")
    void sameNameInSameMonth() {
        prepareCreate(true);

        assertThatThrownBy(() -> invoiceService.postInvoice(internet, USER_ID))
                .isInstanceOf(BusinessException.class);

        verify(invoiceRepository, never()).save(any());
    }

    @Test
    @DisplayName("PUT e PATCH em fatura de outro usuário dão 404 e não alteram nada")
    void cannotEditInvoiceOfAnotherUser() {
        when(invoiceRepository.findByIdAndUserId(9, USER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> invoiceService.putInvoice(9, internet, USER_ID))
                .isInstanceOf(EntityNotFoundException.class);
        assertThatThrownBy(() -> invoiceService.patchInvoice(9, null, USER_ID))
                .isInstanceOf(EntityNotFoundException.class);

        verifyNoInteractions(invoiceMapper);
    }
}
