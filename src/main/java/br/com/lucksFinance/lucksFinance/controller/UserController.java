package br.com.lucksFinance.lucksFinance.controller;

import br.com.lucksFinance.lucksFinance.infra.security.UserDetailsImp;
import br.com.lucksFinance.lucksFinance.model.dtos.userDTO.ChangePasswordDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.userDTO.UserPatchDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.userDTO.UserResponseDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.userDTO.UserUpdateDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.userDTO.UserUpdateResponseDTO;
import br.com.lucksFinance.lucksFinance.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/usuario")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<UserResponseDTO> getMe(@AuthenticationPrincipal UserDetailsImp user) {
        return ResponseEntity.ok(userService.getMe(user.getId()));
    }

    @PutMapping
    public ResponseEntity<UserUpdateResponseDTO> putUser(@RequestBody @Valid UserUpdateDTO data,
                                                         @AuthenticationPrincipal UserDetailsImp user) {
        return ResponseEntity.ok(userService.putUser(data, user.getId()));
    }

    @PatchMapping
    public ResponseEntity<UserUpdateResponseDTO> patchUser(@RequestBody @Valid UserPatchDTO data,
                                                           @AuthenticationPrincipal UserDetailsImp user) {
        return ResponseEntity.ok(userService.patchUser(data, user.getId()));
    }

    @PatchMapping("/senha")
    public ResponseEntity<Void> changePassword(@RequestBody @Valid ChangePasswordDTO data,
                                               @AuthenticationPrincipal UserDetailsImp user) {
        userService.changePassword(data, user.getId());
        return ResponseEntity.noContent().build();
    }
}
