package br.com.lucksFinance.lucksFinance.mappers;

import br.com.lucksFinance.lucksFinance.model.dtos.userDTO.UserPatchDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.userDTO.UserRequestDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.userDTO.UserResponseDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.userDTO.UserUpdateDTO;
import br.com.lucksFinance.lucksFinance.model.entities.UserEntity;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userPassword", ignore = true)
    UserEntity toEntity(UserRequestDTO dto);

    UserResponseDTO toResponse(UserEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userPassword", ignore = true)
    void updateUser(UserUpdateDTO dto, @MappingTarget UserEntity user);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userPassword", ignore = true)
    void patchUser(UserPatchDTO dto, @MappingTarget UserEntity user);
}
