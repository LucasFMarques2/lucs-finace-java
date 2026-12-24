package br.com.lucksFinance.lucksFinance.service;

import br.com.lucksFinance.lucksFinance.infra.exception.BusinessException;
import br.com.lucksFinance.lucksFinance.mappers.InvoiceMapper;
import br.com.lucksFinance.lucksFinance.model.dtos.inoivceDTO.InvoicePatchDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.inoivceDTO.InvoiceRequestDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.inoivceDTO.InvoiceResponseDTO;
import br.com.lucksFinance.lucksFinance.model.entities.InvoiceEntity;
import br.com.lucksFinance.lucksFinance.model.repo.InvoiceRepository;
import br.com.lucksFinance.lucksFinance.model.repo.UserReposytory;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.util.List;

@Service
public class InvoiceService {

    /** Uma conta só não pode encher o banco gratuito. */
    private static final int MAX_INVOICES = 3000;

    private final InvoiceRepository invoiceRepository;
    private final InvoiceMapper invoiceMapper;
    private final UserReposytory userReposytory;

    public InvoiceService(InvoiceRepository invoiceRepository, InvoiceMapper invoiceMapper, UserReposytory userReposytory) {
        this.invoiceRepository = invoiceRepository;
        this.invoiceMapper = invoiceMapper;
        this.userReposytory = userReposytory;
    }

    public List<InvoiceResponseDTO> getAllInvoice(Integer userId) {
        return invoiceMapper.toResponseList(invoiceRepository.findByUserId(userId));
    }

    public InvoiceResponseDTO getInvoiceById(Integer id, Integer userId) {
        return invoiceRepository.findByIdAndUserId(id, userId)
                .map(invoiceMapper::toResponse)
                .orElseThrow(() -> new EntityNotFoundException("Fatura não encontrada"));
    }

    public InvoiceResponseDTO postInvoice(InvoiceRequestDTO data, Integer userId){
        if (invoiceRepository.countByUserId(userId) >= MAX_INVOICES) {
            throw new BusinessException("Você atingiu o limite de " + MAX_INVOICES + " faturas");
        }
        InvoiceEntity invoiceEntity = invoiceMapper.toEntity(data);

        invoiceEntity.setUser(userReposytory.findById(userId)
                .orElseThrow(()-> new EntityNotFoundException("Usuário não encontrado")));

        // faturas fixas repetem o nome todo mês: só não pode repetir dentro do mesmo mês
        YearMonth month = YearMonth.from(data.dueDate());
        if (invoiceRepository.existsByNameAndUserIdAndDueDateBetween(
                data.name(), userId, month.atDay(1), month.atEndOfMonth())) {
            throw new BusinessException("Você já tem uma fatura com esse nome neste mês");
        }
        return invoiceMapper.toResponse(invoiceRepository.save(invoiceEntity));
    }


    @Transactional
    public InvoiceResponseDTO putInvoice(Integer id, InvoiceRequestDTO data, Integer userId){
        InvoiceEntity invoiceEntity = invoiceRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new EntityNotFoundException("Fatura não encontrada"));

        invoiceMapper.updateInvoice(data, invoiceEntity);


        return invoiceMapper.toResponse(invoiceEntity);
    }

    @Transactional
    public InvoiceResponseDTO patchInvoice(Integer id, InvoicePatchDTO data, Integer userId){
        InvoiceEntity invoiceEntity = invoiceRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new EntityNotFoundException("Fatura não encontrada"));

        invoiceMapper.patchInvoice(data, invoiceEntity);

        return invoiceMapper.toResponse(invoiceEntity);
    }

    @Transactional
    public void deleteInvoice(Integer id, Integer userId){
        InvoiceEntity invoiceEntity = invoiceRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new EntityNotFoundException("Fatura não encontrada"));
        invoiceRepository.delete(invoiceEntity);
    }


}
