package org.imt.locationautoapi.adapter.in.rest.dto;

import java.time.LocalDate;
import java.util.Map;

public record CustomerResponse(
        Long id,
        String lastName,
        String firstName,
        LocalDate birthDate,
        String driverLicenseNumber,
        String address,
        Map<String, String> links) {
}
