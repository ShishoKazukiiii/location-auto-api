package org.imt.locationautoapi.adapter.in.rest.dto;

import java.time.LocalDate;

public record ContractResponse(
        Long id,
        Long customerId,
        String registrationNumber,
        LocalDate startDate,
        LocalDate endDate,
        String state) {
}
