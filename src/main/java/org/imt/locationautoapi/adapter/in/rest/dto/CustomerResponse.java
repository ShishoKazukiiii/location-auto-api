package org.imt.locationautoapi.adapter.in.rest.dto;

import java.time.LocalDate;

public record CustomerResponse(
        Long id,
        String lastName,
        String firstName,
        LocalDate birthDate,
        String driverLicenseNumber,
        String address) {
}
