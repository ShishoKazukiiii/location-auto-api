package org.imt.locationautoapi.adapter.in.rest.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record VehicleStateRequest(
        @NotNull @Pattern(regexp = "BROKEN_DOWN", message = "accepte seulement BROKEN_DOWN")
        String state) {
}
