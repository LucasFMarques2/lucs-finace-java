package br.com.lucksFinance.lucksFinance.service;

import br.com.lucksFinance.lucksFinance.infra.exception.BusinessException;
import br.com.lucksFinance.lucksFinance.infra.security.PasswordRules;
import br.com.lucksFinance.lucksFinance.infra.security.TokenService;
import br.com.lucksFinance.lucksFinance.infra.security.UserDetailsImp;
import br.com.lucksFinance.lucksFinance.mappers.UserMapper;
import br.com.lucksFinance.lucksFinance.model.dtos.userDTO.ChangePasswordDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.userDTO.UserPatchDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.userDTO.UserResponseDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.userDTO.UserUpdateDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.userDTO.UserUpdateResponseDTO;
import br.com.lucksFinance.lucksFinance.model.entities.UserEntity;
import br.com.lucksFinance.lucksFinance.model.repo.UserReposytory;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserReposytory userReposytory;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public UserService(UserReposytory userReposytory,
                       UserMapper userMapper,
                       PasswordEncoder passwordEncoder,
                       TokenService tokenService) {
        this.userReposytory = userReposytory;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    @Transactional(readOnly = true)
    public UserResponseDTO getMe(Integer userId) {
        return userMapper.toResponse(findUser(userId));
    }

    @Transactional
    public UserUpdateResponseDTO putUser(UserUpdateDTO data, Integer userId) {
        UserEntity user = findUser(userId);
        validateEmail(data.userEmail(), userId);

        userMapper.updateUser(data, user);

        return buildUpdateResponse(user);
    }

    @Transactional
    public UserUpdateResponseDTO patchUser(UserPatchDTO data, Integer userId) {
        UserEntity user = findUser(userId);

        if (data.userEmail() != null) {
            validateEmail(data.userEmail(), userId);
        }

        userMapper.patchUser(data, user);

        return buildUpdateResponse(user);
    }

    @Transactional
    public void changePassword(ChangePasswordDTO data, Integer userId) {
        PasswordRules.validateLength(data.newPassword());
        UserEntity user = findUser(userId);

        if (!passwordEncoder.matches(data.currentPassword(), user.getUserPassoword())) {
            throw new BusinessException("Senha atual incorreta");
        }

        if (passwordEncoder.matches(data.newPassword(), user.getUserPassoword())) {
            throw new BusinessException("A nova senha deve ser diferente da atual");
        }

        user.setUserPassword(passwordEncoder.encode(data.newPassword()));
    }

    private UserEntity findUser(Integer userId) {
        return userReposytory.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Usuário não encontrado"));
    }

    private void validateEmail(String email, Integer userId) {
        if (userReposytory.existsByUserEmailAndIdNot(email, userId)) {
            throw new BusinessException("Este email já está em uso");
        }
    }

    private UserUpdateResponseDTO buildUpdateResponse(UserEntity user) {
        String token = tokenService.generaToken(UserDetailsImp.from(user));
        return new UserUpdateResponseDTO(userMapper.toResponse(user), token);
    }
}
