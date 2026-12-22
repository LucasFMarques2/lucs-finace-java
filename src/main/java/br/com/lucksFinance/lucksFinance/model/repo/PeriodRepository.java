package br.com.lucksFinance.lucksFinance.model.repo;

import br.com.lucksFinance.lucksFinance.model.entities.PeriodEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PeriodRepository extends JpaRepository<PeriodEntity, Integer> {

    Optional<PeriodEntity> findByIdAndUserId(Integer id, Integer userId);

    List<PeriodEntity> findByUserId(Integer userId);
}
