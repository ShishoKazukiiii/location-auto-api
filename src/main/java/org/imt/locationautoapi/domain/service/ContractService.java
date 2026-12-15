package org.imt.locationautoapi.domain.service;

import org.imt.locationautoapi.domain.event.ContractCancelledEvent;
import org.imt.locationautoapi.domain.event.ContractConfirmedEvent;
import org.imt.locationautoapi.domain.event.ContractLateEvent;
import org.imt.locationautoapi.domain.exception.ContractNotFoundException;
import org.imt.locationautoapi.domain.exception.CustomerNotFoundException;
import org.imt.locationautoapi.domain.exception.InvalidPeriodException;
import org.imt.locationautoapi.domain.exception.VehicleNotFoundException;
import org.imt.locationautoapi.domain.exception.VehicleUnavailableException;
import org.imt.locationautoapi.domain.model.Contract;
import org.imt.locationautoapi.domain.model.ContractState;
import org.imt.locationautoapi.domain.model.Period;
import org.imt.locationautoapi.domain.model.Vehicle;
import org.imt.locationautoapi.domain.port.in.CancelContractUseCase;
import org.imt.locationautoapi.domain.port.in.CheckLateContractsUseCase;
import org.imt.locationautoapi.domain.port.in.CreateContractUseCase;
import org.imt.locationautoapi.domain.port.in.FindContractUseCase;
import org.imt.locationautoapi.domain.port.in.ReturnVehicleUseCase;
import org.imt.locationautoapi.domain.port.in.StartDueContractsUseCase;
import org.imt.locationautoapi.domain.port.out.ContractEventPublisher;
import org.imt.locationautoapi.domain.port.out.ContractRepository;
import org.imt.locationautoapi.domain.port.out.CustomerRepository;
import org.imt.locationautoapi.domain.port.out.VehicleRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ContractService implements CreateContractUseCase, FindContractUseCase, CancelContractUseCase,
        ReturnVehicleUseCase, StartDueContractsUseCase, CheckLateContractsUseCase {

    private final ContractRepository contractRepository;
    private final CustomerRepository customerRepository;
    private final VehicleRepository vehicleRepository;
    private final ContractEventPublisher eventPublisher;
    private final Clock clock;

    public ContractService(ContractRepository contractRepository, CustomerRepository customerRepository,
                           VehicleRepository vehicleRepository, ContractEventPublisher eventPublisher,
                           Clock clock) {
        this.contractRepository = contractRepository;
        this.customerRepository = customerRepository;
        this.vehicleRepository = vehicleRepository;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Override
    public Contract create(Long customerId, String registrationNumber, Period period) {
        LocalDate today = LocalDate.now(clock);
        if (period.startsBefore(today)) {
            throw InvalidPeriodException.startInThePast(period.startDate());
        }
        if (customerRepository.findById(customerId).isEmpty()) {
            throw new CustomerNotFoundException(customerId);
        }
        Vehicle vehicle = findVehicle(registrationNumber);
        if (vehicle.isBrokenDown()) {
            throw VehicleUnavailableException.brokenDown(registrationNumber);
        }
        boolean alreadyRented = contractRepository.findByRegistrationNumber(registrationNumber).stream()
                .anyMatch(existing -> existing.occupiesVehicleDuring(period, today));
        if (alreadyRented) {
            throw VehicleUnavailableException.alreadyRented(registrationNumber);
        }
        Contract saved = contractRepository.save(new Contract(customerId, registrationNumber, period));
        eventPublisher.publish(new ContractConfirmedEvent(saved.getId(), customerId, registrationNumber,
                period.startDate(), period.endDate()));
        return saved;
    }

    @Override
    public Contract findById(Long id) {
        return contractRepository.findById(id).orElseThrow(() -> new ContractNotFoundException(id));
    }

    @Override
    public List<Contract> findAll() {
        return contractRepository.findAll();
    }

    @Override
    public List<Contract> findByCustomer(Long customerId) {
        if (customerRepository.findById(customerId).isEmpty()) {
            throw new CustomerNotFoundException(customerId);
        }
        return contractRepository.findByCustomerId(customerId);
    }

    @Override
    public List<Contract> findByVehicle(String registrationNumber) {
        findVehicle(registrationNumber);
        return contractRepository.findByRegistrationNumber(registrationNumber);
    }

    @Override
    public Contract cancel(Long contractId) {
        Contract contract = findById(contractId);
        contract.cancel();
        Contract saved = contractRepository.save(contract);
        publishCancellation(saved, ContractCancelledEvent.Reason.CUSTOMER_REQUEST);
        return saved;
    }

    @Override
    public Contract returnVehicle(Long contractId) {
        Contract contract = findById(contractId);
        contract.complete();
        Vehicle vehicle = findVehicle(contract.getRegistrationNumber());
        vehicle.giveBack();
        vehicleRepository.save(vehicle);
        return contractRepository.save(contract);
    }

    @Override
    public List<Contract> checkLateContracts() {
        LocalDate today = LocalDate.now(clock);
        List<Contract> lateContracts = new ArrayList<>();
        for (Contract contract : contractRepository.findByState(ContractState.IN_PROGRESS)) {
            if (contract.isOverdueOn(today)) {
                contract.markLate();
                Contract saved = contractRepository.save(contract);
                eventPublisher.publish(new ContractLateEvent(saved.getId(), saved.getCustomerId(),
                        saved.getRegistrationNumber(), saved.getPeriod().endDate()));
                lateContracts.add(saved);
            }
        }
        return lateContracts;
    }

    @Override
    public List<Contract> startDueContracts() {
        LocalDate today = LocalDate.now(clock);
        List<Contract> dueContracts = contractRepository.findByState(ContractState.PENDING).stream()
                .filter(contract -> contract.isDueOn(today))
                .sorted(Comparator.comparing(contract -> contract.getPeriod().startDate()))
                .toList();
        List<Contract> processedContracts = new ArrayList<>();
        for (Contract contract : dueContracts) {
            processedContracts.add(startOrCancel(contract));
        }
        return processedContracts;
    }

    private Contract startOrCancel(Contract contract) {
        Vehicle vehicle = findVehicle(contract.getRegistrationNumber());
        boolean vehicleNotReturned = contractRepository.findByRegistrationNumber(contract.getRegistrationNumber())
                .stream()
                .anyMatch(Contract::holdsVehicle);
        if (vehicle.isBrokenDown() || vehicleNotReturned) {
            contract.cancel();
            Contract saved = contractRepository.save(contract);
            publishCancellation(saved, vehicle.isBrokenDown()
                    ? ContractCancelledEvent.Reason.VEHICLE_BROKEN_DOWN
                    : ContractCancelledEvent.Reason.VEHICLE_NOT_RETURNED);
            return saved;
        }
        vehicle.rent();
        vehicleRepository.save(vehicle);
        contract.start();
        return contractRepository.save(contract);
    }

    private void publishCancellation(Contract contract, ContractCancelledEvent.Reason reason) {
        eventPublisher.publish(new ContractCancelledEvent(
                contract.getId(), contract.getCustomerId(), contract.getRegistrationNumber(), reason));
    }

    private Vehicle findVehicle(String registrationNumber) {
        return vehicleRepository.findByRegistrationNumber(registrationNumber)
                .orElseThrow(() -> new VehicleNotFoundException(registrationNumber));
    }
}
