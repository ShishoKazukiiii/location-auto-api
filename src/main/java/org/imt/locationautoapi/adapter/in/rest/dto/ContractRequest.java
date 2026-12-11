package org.imt.locationautoapi.adapter.in.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record ContractRequest(
        @NotNull Long customerId,
        @NotBlank String registrationNumber,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate) {
}
