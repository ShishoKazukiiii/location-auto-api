package org.imt.locationautoapi.adapter.in.rest.dto;

import java.time.LocalDate;

public record VehicleResponse(
        String registrationNumber,
        String brand,
        String model,
        String engine,
        String color,
        LocalDate acquisitionDate,
        String state) {
}
