package br.com.lucksFinance.lucksFinance.model.repo;

import br.com.lucksFinance.lucksFinance.model.entities.BalanceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BalanceRepository extends JpaRepository<BalanceEntity, Integer> {
    Optional<BalanceEntity> findById(Integer id);

    Optional<BalanceEntity> findByIdAndUserId(Integer id, Integer userId);

    long countByUserId(Integer userId);
    List<BalanceEntity> findByUserId(Integer userId);

    List<BalanceEntity> findByUserIdAndDayOfPaymentBetweenOrderByDayOfPaymentAsc(Integer userId, LocalDate start, LocalDate end);
}
