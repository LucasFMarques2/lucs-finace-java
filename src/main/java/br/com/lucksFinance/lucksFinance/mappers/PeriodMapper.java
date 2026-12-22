package br.com.lucksFinance.lucksFinance.mappers;

import br.com.lucksFinance.lucksFinance.model.dtos.periodDTO.PeriodRequestDTO;
import br.com.lucksFinance.lucksFinance.model.entities.PeriodEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;


@Mapper(componentModel = "spring")
public interface PeriodMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "fixed", ignore = true)
    @Mapping(target = "repeatUntil", ignore = true)
    @Mapping(source = "year", target = "referenceYear")
    @Mapping(source = "month", target = "referenceMonth")
    PeriodEntity toEntity(PeriodRequestDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "fixed", ignore = true)
    @Mapping(target = "repeatUntil", ignore = true)
    @Mapping(source = "year", target = "referenceYear")
    @Mapping(source = "month", target = "referenceMonth")
    void updatePeriod(PeriodRequestDTO dto, @MappingTarget PeriodEntity periodEntity);
}
