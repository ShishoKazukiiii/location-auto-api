package org.imt.locationautoapi.domain.exception;

import java.time.LocalDate;

public class InvalidPeriodException extends DomainException {

    private InvalidPeriodException(String message) {
        super(message);
    }

    public static InvalidPeriodException endBeforeStart(LocalDate startDate, LocalDate endDate) {
        return new InvalidPeriodException(
                "Période invalide : la fin (" + endDate + ") ne peut pas précéder le début (" + startDate + ").");
    }

    public static InvalidPeriodException startInThePast(LocalDate startDate) {
        return new InvalidPeriodException(
                "Période invalide : une location ne peut pas commencer dans le passé (" + startDate + ").");
    }
}
