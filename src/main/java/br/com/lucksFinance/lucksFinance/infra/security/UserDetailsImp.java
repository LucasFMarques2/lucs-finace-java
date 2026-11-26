package br.com.lucksFinance.lucksFinance.infra.security;


import br.com.lucksFinance.lucksFinance.model.dtos.userDTO.UserRequestDTO;
import br.com.lucksFinance.lucksFinance.model.entities.UserEntity;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class UserDetailsImp implements UserDetails {

    private final Integer id;
    private final String userName;
    private final String userEmail;
    private final String userPassword;

    public UserDetailsImp(Integer id, String userName, String userEmail, String userPassword) {
        this.id = id;
        this.userName = userName;
        this.userEmail = userEmail;
        this.userPassword = userPassword;
    }

    public static UserDetailsImp from(UserEntity user){
        return new UserDetailsImp(user.getId(), user.getUserName(), user.getUserEmail(), user.getUserPassoword());
    }

    public Integer getId() {
        return this.id;
    }

    public String getEmail() {
        return this.userEmail;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }

    @Override
    public @Nullable String getPassword() {
        return this.userPassword;
    }

    @Override
    public String getUsername() {
        return this.userEmail;
    }
}
