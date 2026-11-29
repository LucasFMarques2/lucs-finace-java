package br.com.lucksFinance.lucksFinance.model.repo;

import br.com.lucksFinance.lucksFinance.model.entities.InvoiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<InvoiceEntity, Integer> {
    Optional<InvoiceEntity> findByIdAndUserId(Integer id, Integer userID);

    boolean existsByNameAndUserId(String name, Integer userId);

    List<InvoiceEntity> findByUserId(Integer userID);

}
