package org.imt.locationautoapi.adapter.in.rest.dto;

import java.time.LocalDate;
import java.util.Map;

public record ContractResponse(
        Long id,
        Long customerId,
        String registrationNumber,
        LocalDate startDate,
        LocalDate endDate,
        String state,
        Map<String, String> links) {
}
