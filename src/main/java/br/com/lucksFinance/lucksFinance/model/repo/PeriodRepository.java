package br.com.lucksFinance.lucksFinance.model.repo;

import br.com.lucksFinance.lucksFinance.model.entities.PeriodEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PeriodRepository extends JpaRepository<PeriodEntity, Integer> {

    Optional<PeriodEntity> findByIdAndUserId(Integer id, Integer userId);

    List<PeriodEntity> findByUserIdAndReferenceYearAndReferenceMonthOrderByStartDayAsc(
            Integer userId, Integer referenceYear, Integer referenceMonth);

    @Query("""
            select count(p) > 0 from PeriodEntity p
            where p.user.id = :userId
              and p.referenceYear = :year
              and p.referenceMonth = :month
              and p.startDay <= :endDay
              and p.endDay >= :startDay
              and p.id <> :ignoreId
            """)
    boolean existsOverlap(@Param("userId") Integer userId,
                          @Param("year") Integer year,
                          @Param("month") Integer month,
                          @Param("startDay") Integer startDay,
                          @Param("endDay") Integer endDay,
                          @Param("ignoreId") Integer ignoreId);
}
