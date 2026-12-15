package org.imt.locationautoapi.domain.event;

import java.time.LocalDate;

public record ContractLateEvent(Long contractId, Long customerId, String registrationNumber, LocalDate endDate)
        implements ContractEvent {
}
