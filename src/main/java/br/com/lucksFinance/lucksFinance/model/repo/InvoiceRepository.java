package br.com.lucksFinance.lucksFinance.model.repo;

import br.com.lucksFinance.lucksFinance.model.entities.InvoiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoiceRepository extends JpaRepository<InvoiceEntity, Integer> {
}
