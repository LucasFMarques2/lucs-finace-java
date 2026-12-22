package br.com.lucksFinance.lucksFinance.service;

import br.com.lucksFinance.lucksFinance.model.entities.PeriodEntity;

import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;

/**
 * Regras dos períodos fixos.
 * Um período fixo é um registro só: vale do mês em que foi criado até repeatUntil (ou sem fim).
 */
final class PeriodSchedule {

    /** Dia final de um período fixo que vai até o fim do mês, seja o mês de 28, 30 ou 31 dias. */
    static final int LAST_DAY = 31;

    private PeriodSchedule() {
    }

    static YearMonth startMonth(PeriodEntity period) {
        return YearMonth.of(period.getReferenceYear(), period.getReferenceMonth());
    }

    static boolean isActive(PeriodEntity period, YearMonth month) {
        YearMonth start = startMonth(period);
        if (!period.isFixed()) return start.equals(month);

        return !month.isBefore(start)
                && (period.getRepeatUntil() == null || !month.isAfter(YearMonth.from(period.getRepeatUntil())));
    }

    /** Períodos que aparecem no mês. O período próprio do mês tem prioridade sobre o fixo que cai nos mesmos dias. */
    static List<PeriodEntity> visibleIn(List<PeriodEntity> all, YearMonth month) {
        List<PeriodEntity> active = all.stream()
                .filter(period -> isActive(period, month) && period.getStartDay() <= month.lengthOfMonth())
                .toList();
        List<PeriodEntity> own = active.stream().filter(period -> !period.isFixed()).toList();

        return active.stream()
                .filter(period -> !period.isFixed() || own.stream()
                        .noneMatch(other -> overlaps(period, other.getStartDay(), other.getEndDay())))
                .sorted(Comparator.comparing(PeriodEntity::getStartDay))
                .toList();
    }

    static boolean overlaps(PeriodEntity period, int startDay, int endDay) {
        return period.getStartDay() <= endDay && period.getEndDay() >= startDay;
    }

    static int endDayIn(PeriodEntity period, YearMonth month) {
        return Math.min(period.getEndDay(), month.lengthOfMonth());
    }

    /** Dia final a gravar: um período fixo que termina no último dia do mês termina no último dia de todos. */
    static int endDayToStore(int endDay, boolean fixed, YearMonth month) {
        return fixed && endDay == month.lengthOfMonth() ? LAST_DAY : endDay;
    }
}
