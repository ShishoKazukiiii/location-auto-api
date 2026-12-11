package org.imt.locationautoapi.adapter.out.persistence;

import org.imt.locationautoapi.adapter.out.persistence.mapper.VehiclePersistenceMapper;
import org.imt.locationautoapi.adapter.out.persistence.repository.VehicleJpaRepository;
import org.imt.locationautoapi.domain.model.Vehicle;
import org.imt.locationautoapi.domain.port.out.VehicleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class VehiclePersistenceAdapter implements VehicleRepository {

    private static final Logger LOGGER = LoggerFactory.getLogger(VehiclePersistenceAdapter.class);

    private final VehicleJpaRepository vehicleJpaRepository;
    private final VehiclePersistenceMapper mapper;

    public VehiclePersistenceAdapter(VehicleJpaRepository vehicleJpaRepository, VehiclePersistenceMapper mapper) {
        this.vehicleJpaRepository = vehicleJpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<Vehicle> findByRegistrationNumber(String registrationNumber) {
        return vehicleJpaRepository.findById(registrationNumber).map(mapper::toDomain);
    }

    @Override
    public List<Vehicle> findAll() {
        return vehicleJpaRepository.findAll(Sort.by("registrationNumber")).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Vehicle save(Vehicle vehicle) {
        Vehicle saved = mapper.toDomain(vehicleJpaRepository.save(mapper.toEntity(vehicle)));
        LOGGER.info("Enregistrement en base : véhicule {} ({})", saved.getRegistrationNumber(), saved.getState());
        return saved;
    }
}
