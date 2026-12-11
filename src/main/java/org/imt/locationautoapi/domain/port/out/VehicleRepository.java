package org.imt.locationautoapi.domain.port.out;

import org.imt.locationautoapi.domain.model.Vehicle;

import java.util.List;
import java.util.Optional;

public interface VehicleRepository {

    Optional<Vehicle> findByRegistrationNumber(String registrationNumber);

    List<Vehicle> findAll();

    Vehicle save(Vehicle vehicle);
}
