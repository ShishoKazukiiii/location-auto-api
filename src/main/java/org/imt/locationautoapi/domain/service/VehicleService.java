package org.imt.locationautoapi.domain.service;

import org.imt.locationautoapi.domain.event.ContractCancelledEvent;
import org.imt.locationautoapi.domain.exception.VehicleAlreadyExistsException;
import org.imt.locationautoapi.domain.exception.VehicleNotFoundException;
import org.imt.locationautoapi.domain.model.Contract;
import org.imt.locationautoapi.domain.model.Vehicle;
import org.imt.locationautoapi.domain.port.in.CreateVehicleUseCase;
import org.imt.locationautoapi.domain.port.in.DeclareVehicleBrokenDownUseCase;
import org.imt.locationautoapi.domain.port.in.FindVehicleUseCase;
import org.imt.locationautoapi.domain.port.out.ContractEventPublisher;
import org.imt.locationautoapi.domain.port.out.ContractRepository;
import org.imt.locationautoapi.domain.port.out.VehicleRepository;

import java.util.List;

public class VehicleService implements CreateVehicleUseCase, FindVehicleUseCase, DeclareVehicleBrokenDownUseCase {

    private final VehicleRepository vehicleRepository;
    private final ContractRepository contractRepository;
    private final ContractEventPublisher eventPublisher;

    public VehicleService(VehicleRepository vehicleRepository, ContractRepository contractRepository,
                          ContractEventPublisher eventPublisher) {
        this.vehicleRepository = vehicleRepository;
        this.contractRepository = contractRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public Vehicle create(Vehicle vehicle) {
        if (vehicleRepository.findByRegistrationNumber(vehicle.getRegistrationNumber()).isPresent()) {
            throw new VehicleAlreadyExistsException(vehicle.getRegistrationNumber());
        }
        return vehicleRepository.save(vehicle);
    }

    @Override
    public Vehicle findByRegistrationNumber(String registrationNumber) {
        return vehicleRepository.findByRegistrationNumber(registrationNumber)
                .orElseThrow(() -> new VehicleNotFoundException(registrationNumber));
    }

    @Override
    public List<Vehicle> findAll() {
        return vehicleRepository.findAll();
    }

    @Override
    public Vehicle declareBrokenDown(String registrationNumber) {
        Vehicle vehicle = findByRegistrationNumber(registrationNumber);
        vehicle.declareBrokenDown();
        for (Contract contract : contractRepository.findByRegistrationNumber(registrationNumber)) {
            if (contract.isPending()) {
                contract.cancel();
                contractRepository.save(contract);
                eventPublisher.publish(new ContractCancelledEvent(contract.getId(), contract.getCustomerId(),
                        registrationNumber, ContractCancelledEvent.Reason.VEHICLE_BROKEN_DOWN));
            }
        }
        return vehicleRepository.save(vehicle);
    }
}
