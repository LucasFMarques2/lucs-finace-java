package br.com.lucksFinance.lucksFinance.mappers;

import br.com.lucksFinance.lucksFinance.model.dtos.BalanceDTO.BalancePatchDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.BalanceDTO.BalanceRequestDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.BalanceDTO.BalanceResponseDTO;
import br.com.lucksFinance.lucksFinance.model.entities.BalanceEntity;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring")
public interface BalanceMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    BalanceEntity toEntity(BalanceRequestDTO dto);

    BalanceResponseDTO toResponse(BalanceEntity entity);

    void updateBalance(BalanceRequestDTO dto, @MappingTarget BalanceEntity balanceEntity);

    @BeanMapping(nullValuePropertyMappingStrategy =  NullValuePropertyMappingStrategy.IGNORE)
    void patchBalance(BalancePatchDTO dto, @MappingTarget BalanceEntity balanceEntity);

    List<BalanceResponseDTO> toResponseList(List<BalanceEntity> entities);
}
