package org.imt.locationautoapi.domain.service;

import org.imt.locationautoapi.domain.event.ContractCancelledEvent;
import org.imt.locationautoapi.domain.exception.InvalidStateTransitionException;
import org.imt.locationautoapi.domain.exception.VehicleAlreadyExistsException;
import org.imt.locationautoapi.domain.model.Contract;
import org.imt.locationautoapi.domain.model.ContractState;
import org.imt.locationautoapi.domain.model.Period;
import org.imt.locationautoapi.domain.model.Vehicle;
import org.imt.locationautoapi.domain.model.VehicleState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class VehicleServiceTest {

    private static final String CLIO = "AA-111-AA";
    private static final String YARIS = "DD-444-DD";
    private static final LocalDate DAY = LocalDate.of(2026, 12, 20);

    private final InMemoryContractRepository contracts = new InMemoryContractRepository();
    private final RecordingEventPublisher events = new RecordingEventPublisher();
    private final VehicleService service = new VehicleService(new InMemoryVehicleRepository(), contracts, events);

    @BeforeEach
    void createVehicles() {
        service.create(vehicle(CLIO));
        service.create(vehicle(YARIS));
    }

    @Test
    void refusesARegistrationNumberAlreadyUsed() {
        assertThrows(VehicleAlreadyExistsException.class, () -> service.create(vehicle(CLIO)));
    }

    @Test
    void breakdownCancelsOnlyThePendingContractsOfTheVehicle() {
        Contract pending = saveContract(CLIO, ContractState.PENDING);
        Contract completed = saveContract(CLIO, ContractState.COMPLETED);
        Contract otherVehicle = saveContract(YARIS, ContractState.PENDING);

        Vehicle vehicle = service.declareBrokenDown(CLIO);

        assertEquals(VehicleState.BROKEN_DOWN, vehicle.getState());
        assertEquals(ContractState.CANCELLED, stateOf(pending));
        assertEquals(ContractState.COMPLETED, stateOf(completed));
        assertEquals(ContractState.PENDING, stateOf(otherVehicle));
        assertEquals(List.of(new ContractCancelledEvent(pending.getId(), 1L, CLIO,
                ContractCancelledEvent.Reason.VEHICLE_BROKEN_DOWN)), events.events(ContractCancelledEvent.class));
    }

    @Test
    void refusesToDeclareTheSameBreakdownTwice() {
        service.declareBrokenDown(CLIO);

        assertThrows(InvalidStateTransitionException.class, () -> service.declareBrokenDown(CLIO));
    }

    private Contract saveContract(String registrationNumber, ContractState state) {
        return contracts.save(new Contract(null, 1L, registrationNumber, new Period(DAY, DAY.plusDays(3)), state));
    }

    private ContractState stateOf(Contract contract) {
        return contracts.findById(contract.getId()).orElseThrow().getState();
    }

    private static Vehicle vehicle(String registrationNumber) {
        return new Vehicle(registrationNumber, "Renault", "Clio", "Essence", "Rouge", LocalDate.of(2023, 3, 1));
    }
}
