package br.com.lucksFinance.lucksFinance.mappers;

import br.com.lucksFinance.lucksFinance.model.dtos.userDTO.UserRequestDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.userDTO.UserResponseDTO;
import br.com.lucksFinance.lucksFinance.model.entities.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;


@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userPassword", ignore = true)
    UserEntity toEntity(UserRequestDTO dto);

    UserResponseDTO toResponse(UserEntity entity);
}
