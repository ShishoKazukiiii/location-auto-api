package org.imt.locationautoapi.adapter.in.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CustomerRequest(
        @NotBlank @Size(max = 255) String lastName,
        @NotBlank @Size(max = 255) String firstName,
        @NotNull @Past LocalDate birthDate,
        @NotBlank @Size(max = 255) String driverLicenseNumber,
        @NotBlank @Size(max = 255) String address) {
}
