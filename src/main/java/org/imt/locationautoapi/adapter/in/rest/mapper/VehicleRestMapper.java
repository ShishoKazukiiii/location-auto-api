package org.imt.locationautoapi.adapter.in.rest.mapper;

import org.imt.locationautoapi.adapter.in.rest.dto.VehicleRequest;
import org.imt.locationautoapi.adapter.in.rest.dto.VehicleResponse;
import org.imt.locationautoapi.domain.model.Vehicle;
import org.springframework.stereotype.Component;

@Component
public class VehicleRestMapper {

    public Vehicle toDomain(VehicleRequest request) {
        return new Vehicle(RegistrationNumberFormat.normalize(request.registrationNumber()), request.brand().trim(),
                request.model().trim(), request.engine().trim(), request.color().trim(), request.acquisitionDate());
    }

    public VehicleResponse toResponse(Vehicle vehicle) {
        return new VehicleResponse(vehicle.getRegistrationNumber(), vehicle.getBrand(), vehicle.getModel(),
                vehicle.getEngine(), vehicle.getColor(), vehicle.getAcquisitionDate(), vehicle.getState().name());
    }
}
