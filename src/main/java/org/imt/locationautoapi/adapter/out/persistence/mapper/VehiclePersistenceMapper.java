package org.imt.locationautoapi.adapter.out.persistence.mapper;

import org.imt.locationautoapi.adapter.out.persistence.entity.VehicleEntity;
import org.imt.locationautoapi.domain.model.Vehicle;
import org.springframework.stereotype.Component;

@Component
public class VehiclePersistenceMapper {

    public VehicleEntity toEntity(Vehicle vehicle) {
        return new VehicleEntity(vehicle.getRegistrationNumber(), vehicle.getBrand(), vehicle.getModel(),
                vehicle.getEngine(), vehicle.getColor(), vehicle.getAcquisitionDate(), vehicle.getState());
    }

    public Vehicle toDomain(VehicleEntity entity) {
        return new Vehicle(entity.getRegistrationNumber(), entity.getBrand(), entity.getModel(),
                entity.getEngine(), entity.getColor(), entity.getAcquisitionDate(), entity.getState());
    }
}
