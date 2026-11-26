package br.com.lucksFinance.lucksFinance.model.entities;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.util.Objects;

@Entity
@Table(name = "tbl_user")
@JsonPropertyOrder({"id", "userName", "userEmail", "userPassword"})
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank
    private String userName;

    @Column(unique = true, nullable = false)
    private String userEmail;

    @NotBlank
    private String userPassoword;

    public Integer getId(){
        return this.id;
    }

    public String getUserName(){
        return this.userName;
    }

    public void setUserName(String userName){
        this.userName = userName;
    }

    public String getUserEmail(){
        return this.userEmail;
    }

    public void setUserEmail(String userEmail){
        this.userEmail = userEmail;
    }

    public String getUserPassoword(){
        return this.userPassoword;
    }

    public void setUserPassword(String userPassoword){
        this.userPassoword = userPassoword;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        UserEntity that = (UserEntity) o;
        return Objects.equals(id, that.id) && Objects.equals(userEmail, that.userEmail);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, userEmail);
    }
}
