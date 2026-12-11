package org.imt.locationautoapi.adapter.in.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record VehicleRequest(
        @NotBlank @Size(max = 255) String registrationNumber,
        @NotBlank @Size(max = 255) String brand,
        @NotBlank @Size(max = 255) String model,
        @NotBlank @Size(max = 255) String engine,
        @NotBlank @Size(max = 255) String color,
        @NotNull LocalDate acquisitionDate) {
}
