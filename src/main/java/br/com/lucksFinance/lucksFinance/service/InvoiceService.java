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

import java.util.List;

@Service
public class InvoiceService {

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

    public InvoiceResponseDTO newInvoice(InvoiceRequestDTO data, Integer userId){
        InvoiceEntity invoiceEntity = invoiceMapper.toEntity(data);

        invoiceEntity.setUser(userReposytory.findById(userId)
                .orElseThrow(()-> new EntityNotFoundException("Usuário não encontrado")));

        if (invoiceRepository.existsByNameAndUserId(data.name(), userId)) {
            throw new BusinessException("Você já tem uma fatura com esse nome");
        }
        return invoiceMapper.toResponse(invoiceRepository.save(invoiceEntity));
    }


    @Transactional
    public InvoiceResponseDTO updateInvoice(Integer id, InvoiceRequestDTO data, Integer userId){
        InvoiceEntity invoiceEntity = invoiceRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Fatura não encontrada"));

        invoiceEntity.setUser(userReposytory.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Usuário não encontrado")));

        invoiceMapper.updateInvoice(data, invoiceEntity);


        return invoiceMapper.toResponse(invoiceEntity);
    }

    @Transactional
    public InvoiceResponseDTO patchInvoice(Integer id, InvoicePatchDTO data, Integer userId){
        InvoiceEntity invoiceEntity = invoiceRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Fatura não encontrada"));

        invoiceEntity.setUser(userReposytory.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Usuário não encontrado")));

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
