package org.imt.locationautoapi.domain.port.in;

import org.imt.locationautoapi.domain.model.Vehicle;

import java.util.List;

public interface FindVehicleUseCase {

    Vehicle findByRegistrationNumber(String registrationNumber);

    List<Vehicle> findAll();
}
