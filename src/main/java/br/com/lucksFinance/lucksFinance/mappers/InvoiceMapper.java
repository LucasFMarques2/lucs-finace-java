package br.com.lucksFinance.lucksFinance.mappers;

import br.com.lucksFinance.lucksFinance.model.dtos.inoivceDTO.InvoiceRequestDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.inoivceDTO.InvoiceResponseDTO;
import br.com.lucksFinance.lucksFinance.model.entities.InvoiceEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface InvoiceMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    InvoiceEntity toEntity(InvoiceRequestDTO dto);

    InvoiceResponseDTO toResponse(InvoiceEntity entity);

}
