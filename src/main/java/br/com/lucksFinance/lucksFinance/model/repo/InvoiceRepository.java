package br.com.lucksFinance.lucksFinance.model.repo;

import br.com.lucksFinance.lucksFinance.model.entities.InvoiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<InvoiceEntity, Integer> {
    Optional<InvoiceEntity> findByIdAndUserId(Integer id, Integer userID);

    boolean existsByNameAndUserIdAndDueDateBetween(String name, Integer userId, LocalDate start, LocalDate end);
    long countByUserId(Integer userId);
    List<InvoiceEntity> findByUserId(Integer userID);
    List<InvoiceEntity> findByUserIdAndDueDateBetweenOrderByDueDateAsc(Integer userId, LocalDate start, LocalDate end);

}
