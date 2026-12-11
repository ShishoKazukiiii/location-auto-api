package org.imt.locationautoapi.domain.model;

import org.imt.locationautoapi.domain.exception.InvalidPeriodException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PeriodTest {

    private final Period reference = december(20, 27);

    @Test
    void overlapsWhenPeriodsShareSeveralDays() {
        assertTrue(reference.overlaps(december(22, 25)));
        assertTrue(december(18, 30).overlaps(reference));
    }

    @Test
    void overlapsWhenPeriodsShareOnlyOneDay() {
        assertTrue(reference.overlaps(december(27, 30)));
        assertTrue(reference.overlaps(december(18, 20)));
    }

    @Test
    void doesNotOverlapWhenPeriodsFollowEachOther() {
        assertFalse(reference.overlaps(december(28, 30)));
        assertFalse(reference.overlaps(december(15, 19)));
    }

    @Test
    void acceptsASingleDay() {
        assertTrue(december(20, 20).overlaps(reference));
    }

    @Test
    void refusesAnEndBeforeTheStart() {
        assertThrows(InvalidPeriodException.class, () -> december(27, 20));
    }

    private static Period december(int startDay, int endDay) {
        return new Period(LocalDate.of(2026, 12, startDay), LocalDate.of(2026, 12, endDay));
    }
}
