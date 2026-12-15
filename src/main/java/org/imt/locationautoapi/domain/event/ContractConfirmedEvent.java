package org.imt.locationautoapi.domain.event;

import java.time.LocalDate;

public record ContractConfirmedEvent(Long contractId, Long customerId, String registrationNumber,
                                     LocalDate startDate, LocalDate endDate) implements ContractEvent {
}
