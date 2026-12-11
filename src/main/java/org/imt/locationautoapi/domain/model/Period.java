package org.imt.locationautoapi.domain.model;

import org.imt.locationautoapi.domain.exception.InvalidPeriodException;

import java.time.LocalDate;

public record Period(LocalDate startDate, LocalDate endDate) {

    public Period {
        if (startDate == null || endDate == null || endDate.isBefore(startDate)) {
            throw InvalidPeriodException.endBeforeStart(startDate, endDate);
        }
    }

    public boolean overlaps(Period other) {
        return !startDate.isAfter(other.endDate) && !other.startDate.isAfter(endDate);
    }

    public boolean hasStartedOn(LocalDate date) {
        return !startDate.isAfter(date);
    }

    public boolean startsBefore(LocalDate date) {
        return startDate.isBefore(date);
    }

    public boolean isOverOn(LocalDate date) {
        return endDate.isBefore(date);
    }

    public Period extendedTo(LocalDate date) {
        return isOverOn(date) ? new Period(startDate, date) : this;
    }
}
