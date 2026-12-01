package br.com.lucksFinance.lucksFinance.model.repo;

import br.com.lucksFinance.lucksFinance.model.entities.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserReposytory extends JpaRepository<UserEntity, Integer> {
    Optional<UserEntity> findByUserEmail(String email);
    Optional<UserEntity> findById(Integer id);
    boolean existsByUserEmailAndIdNot(String email, Integer id);
    boolean existsByUserEmail(String email);
}
