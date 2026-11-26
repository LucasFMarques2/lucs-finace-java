package br.com.lucksFinance.lucksFinance.mappers;

import br.com.lucksFinance.lucksFinance.model.dtos.authDTO.RegisterDTO;
import br.com.lucksFinance.lucksFinance.model.entities.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RegisterMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userName", source = "name")
    @Mapping(target = "userEmail", source = "email")
    @Mapping(target = "userPassword", ignore = true)
    UserEntity toEntity(RegisterDTO dto);
}
