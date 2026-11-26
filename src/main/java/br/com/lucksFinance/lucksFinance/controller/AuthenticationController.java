package br.com.lucksFinance.lucksFinance.controller;

import br.com.lucksFinance.lucksFinance.infra.security.TokenService;
import br.com.lucksFinance.lucksFinance.infra.security.UserDetailsImp;
import br.com.lucksFinance.lucksFinance.mappers.RegisterMapper;
import br.com.lucksFinance.lucksFinance.model.dtos.authDTO.AuthenticationDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.authDTO.LoginResponseDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.authDTO.RegisterDTO;
import br.com.lucksFinance.lucksFinance.model.dtos.messageDTO.MessageResponseDTO;
import br.com.lucksFinance.lucksFinance.model.entities.UserEntity;
import br.com.lucksFinance.lucksFinance.model.repo.UserReposytory;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthenticationController {

    private final AuthenticationManager authenticationManager;

    private final UserReposytory userReposytory;

    private final TokenService tokenService;

    private final RegisterMapper registerMapper;

    public AuthenticationController(AuthenticationManager authenticationManager, UserReposytory userReposytory, TokenService tokenService, RegisterMapper registerMapper) {
        this.authenticationManager = authenticationManager;
        this.userReposytory = userReposytory;
        this.tokenService = tokenService;
        this.registerMapper = registerMapper;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody @Valid AuthenticationDTO data){
        var usernamePassword = new UsernamePasswordAuthenticationToken(data.email(), data.password());
        var auth = this.authenticationManager.authenticate(usernamePassword);

        UserDetailsImp user = (UserDetailsImp) auth.getPrincipal();
        assert user != null;
        String token = tokenService.generaToken(user);

        return ResponseEntity.ok(new LoginResponseDTO(token));
     }

    @PostMapping("/registro")
    public ResponseEntity<MessageResponseDTO> register(@RequestBody @Valid RegisterDTO data){

        if(userReposytory.existsByUserEmail(data.email())){
            return ResponseEntity.badRequest().build();
        }

        String encryptedPassword = new BCryptPasswordEncoder().encode(data.password());

        UserEntity user = registerMapper.toEntity(data);
        user.setUserPassword(encryptedPassword);

        userReposytory.save(user);

        return ResponseEntity.status(HttpStatus.CREATED).body(new MessageResponseDTO("Usuário cadastrado com sucesso"));
     }


}
