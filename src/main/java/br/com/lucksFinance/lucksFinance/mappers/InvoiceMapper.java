package br.com.lucksFinance.lucksFinance.mappers;

import br.com.lucksFinance.lucksFinance.model.dtos.inoivceDTO.InvoicePatchDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.inoivceDTO.InvoiceRequestDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.inoivceDTO.InvoiceResponseDTO;
import br.com.lucksFinance.lucksFinance.model.entities.InvoiceEntity;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring")
public interface InvoiceMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    InvoiceEntity toEntity(InvoiceRequestDTO dto);

    InvoiceResponseDTO toResponse(InvoiceEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    void updateInvoice(InvoiceRequestDTO dto, @MappingTarget InvoiceEntity invoiceEntity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void patchInvoice(InvoicePatchDTO dto, @MappingTarget InvoiceEntity invoiceEntity);

    List<InvoiceResponseDTO> toResponseList(List<InvoiceEntity> entities);

}
