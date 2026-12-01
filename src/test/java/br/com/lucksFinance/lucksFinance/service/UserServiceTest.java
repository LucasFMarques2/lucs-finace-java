package br.com.lucksFinance.lucksFinance.service;

import br.com.lucksFinance.lucksFinance.TestData;
import br.com.lucksFinance.lucksFinance.infra.exception.BusinessException;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserReposytory userReposytory;
    @Mock
    private UserMapper userMapper;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private TokenService tokenService;

    @InjectMocks
    private UserService userService;

    private static final Integer USER_ID = 1;
    private static final String CURRENT_HASH = "$2a$10$hashDaSenhaAtual";

    private UserEntity user;

    @BeforeEach
    void setUp() {
        user = TestData.user(USER_ID);
    }

    @Test
    @DisplayName("getMe de usuário inexistente dá 404")
    void getMeNotFound() {
        when(userReposytory.findById(USER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getMe(USER_ID))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Nested
    @DisplayName("alterar senha")
    class ChangePassword {

        @BeforeEach
        void userExists() {
            when(userReposytory.findById(USER_ID)).thenReturn(Optional.of(user));
        }

        @Test
        @DisplayName("recusa quando a senha atual está errada")
        void wrongCurrentPassword() {
            when(passwordEncoder.matches("errada", CURRENT_HASH)).thenReturn(false);

            assertThatThrownBy(() -> userService.changePassword(new ChangePasswordDTO("errada", "novaSenha123"), USER_ID))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("Senha atual incorreta");

            verify(passwordEncoder, never()).encode(any());
            assertThat(user.getUserPassoword()).isEqualTo(CURRENT_HASH);
        }

        @Test
        @DisplayName("recusa quando a nova senha é igual à atual")
        void sameAsCurrent() {
            when(passwordEncoder.matches("12345678", CURRENT_HASH)).thenReturn(true);

            assertThatThrownBy(() -> userService.changePassword(new ChangePasswordDTO("12345678", "12345678"), USER_ID))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("diferente");

            verify(passwordEncoder, never()).encode(any());
        }

        @Test
        @DisplayName("salva a nova senha criptografada")
        void savesEncodedPassword() {
            when(passwordEncoder.matches("12345678", CURRENT_HASH)).thenReturn(true);
            when(passwordEncoder.matches("novaSenha123", CURRENT_HASH)).thenReturn(false);
            when(passwordEncoder.encode("novaSenha123")).thenReturn("$2a$10$hashDaNovaSenha");

            userService.changePassword(new ChangePasswordDTO("12345678", "novaSenha123"), USER_ID);

            assertThat(user.getUserPassoword()).isEqualTo("$2a$10$hashDaNovaSenha");
        }
    }

    @Nested
    @DisplayName("alterar dados")
    class UpdateData {

        @BeforeEach
        void userExists() {
            when(userReposytory.findById(USER_ID)).thenReturn(Optional.of(user));
        }

        @Test
        @DisplayName("PATCH com email de outro usuário é recusado")
        void emailInUse() {
            when(userReposytory.existsByUserEmailAndIdNot("outro@gmail.com", USER_ID)).thenReturn(true);

            assertThatThrownBy(() -> userService.patchUser(new UserPatchDTO(null, "outro@gmail.com"), USER_ID))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("já está em uso");

            verify(userMapper, never()).patchUser(any(), any());
        }

        @Test
        @DisplayName("PATCH só com o nome não verifica email e devolve um token novo")
        void patchOnlyName() {
            UserPatchDTO dto = new UserPatchDTO("Lucas F. Marques", null);
            UserResponseDTO response = new UserResponseDTO(USER_ID, "Lucas F. Marques", "lucas@gmail.com");
            when(userMapper.toResponse(user)).thenReturn(response);
            when(tokenService.generaToken(any(UserDetailsImp.class))).thenReturn("token-novo");

            UserUpdateResponseDTO result = userService.patchUser(dto, USER_ID);

            verify(userReposytory, never()).existsByUserEmailAndIdNot(anyString(), anyInt());
            verify(userMapper).patchUser(dto, user);
            assertThat(result.user()).isEqualTo(response);
            assertThat(result.token()).isEqualTo("token-novo");
        }

        @Test
        @DisplayName("PUT verifica o email e atualiza nome e email")
        void putUser() {
            UserUpdateDTO dto = new UserUpdateDTO("Lucas", "novo@gmail.com");
            when(userReposytory.existsByUserEmailAndIdNot("novo@gmail.com", USER_ID)).thenReturn(false);
            when(userMapper.toResponse(user)).thenReturn(new UserResponseDTO(USER_ID, "Lucas", "novo@gmail.com"));
            when(tokenService.generaToken(any(UserDetailsImp.class))).thenReturn("token-novo");

            UserUpdateResponseDTO result = userService.putUser(dto, USER_ID);

            verify(userMapper).updateUser(dto, user);
            assertThat(result.token()).isEqualTo("token-novo");
        }
    }
}
