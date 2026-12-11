package org.imt.locationautoapi.domain.service;

import org.imt.locationautoapi.domain.model.Vehicle;
import org.imt.locationautoapi.domain.port.out.VehicleRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

class InMemoryVehicleRepository implements VehicleRepository {

    private final Map<String, Vehicle> vehicles = new LinkedHashMap<>();

    @Override
    public Optional<Vehicle> findByRegistrationNumber(String registrationNumber) {
        return Optional.ofNullable(vehicles.get(registrationNumber));
    }

    @Override
    public List<Vehicle> findAll() {
        return List.copyOf(vehicles.values());
    }

    @Override
    public Vehicle save(Vehicle vehicle) {
        vehicles.put(vehicle.getRegistrationNumber(), vehicle);
        return vehicle;
    }
}
