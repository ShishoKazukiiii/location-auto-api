package org.imt.locationautoapi.adapter.in.rest.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record ContractStateRequest(
        @NotNull @Pattern(regexp = "CANCELLED|COMPLETED", message = "accepte CANCELLED ou COMPLETED")
        String state) {
}
