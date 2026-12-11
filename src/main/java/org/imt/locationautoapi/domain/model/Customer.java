package org.imt.locationautoapi.domain.model;

import java.time.LocalDate;

public record Customer(
        Long id,
        String lastName,
        String firstName,
        LocalDate birthDate,
        String driverLicenseNumber,
        String address) {

    public Customer(String lastName, String firstName, LocalDate birthDate, String driverLicenseNumber, String address) {
        this(null, lastName, firstName, birthDate, driverLicenseNumber, address);
    }
}
