package org.imt.locationautoapi.adapter.in.rest.dto;

import java.time.LocalDate;
import java.util.Map;

public record VehicleResponse(
        String registrationNumber,
        String brand,
        String model,
        String engine,
        String color,
        LocalDate acquisitionDate,
        String state,
        Map<String, String> links) {
}
