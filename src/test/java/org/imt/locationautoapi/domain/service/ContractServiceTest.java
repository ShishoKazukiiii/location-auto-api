package org.imt.locationautoapi.domain.service;

import org.imt.locationautoapi.domain.event.ContractCancelledEvent;
import org.imt.locationautoapi.domain.event.ContractConfirmedEvent;
import org.imt.locationautoapi.domain.event.ContractLateEvent;
import org.imt.locationautoapi.domain.exception.CustomerNotFoundException;
import org.imt.locationautoapi.domain.exception.InvalidPeriodException;
import org.imt.locationautoapi.domain.exception.InvalidStateTransitionException;
import org.imt.locationautoapi.domain.exception.VehicleNotFoundException;
import org.imt.locationautoapi.domain.exception.VehicleUnavailableException;
import org.imt.locationautoapi.domain.model.Contract;
import org.imt.locationautoapi.domain.model.ContractState;
import org.imt.locationautoapi.domain.model.Customer;
import org.imt.locationautoapi.domain.model.Period;
import org.imt.locationautoapi.domain.model.Vehicle;
import org.imt.locationautoapi.domain.model.VehicleState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ContractServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 10);
    private static final String CLIO = "AA-111-AA";
    private static final Long ALICE = 1L;

    private final InMemoryContractRepository contracts = new InMemoryContractRepository();
    private final InMemoryCustomerRepository customers = new InMemoryCustomerRepository();
    private final InMemoryVehicleRepository vehicles = new InMemoryVehicleRepository();
    private final RecordingEventPublisher events = new RecordingEventPublisher();
    private final ContractService service = serviceOn(TODAY);

    @BeforeEach
    void createAliceAndClio() {
        customers.save(new Customer("Martin", "Alice", LocalDate.of(1990, 4, 12), "LICENSE-1", "Lille"));
        saveClio(VehicleState.AVAILABLE);
    }

    @Test
    void createsAPendingContract() {
        Contract contract = service.create(ALICE, CLIO, period(5, 8));

        assertEquals(ContractState.PENDING, contract.getState());
        assertEquals(1, service.findAll().size());
    }

    @Test
    void refusesAnUnknownCustomerOrVehicle() {
        assertThrows(CustomerNotFoundException.class, () -> service.create(99L, CLIO, period(5, 8)));
        assertThrows(VehicleNotFoundException.class, () -> service.create(ALICE, "ZZ-999-ZZ", period(5, 8)));
    }

    @Test
    void refusesAPeriodThatStartsInThePast() {
        assertThrows(InvalidPeriodException.class, () -> service.create(ALICE, CLIO, period(-1, 3)));
    }

    @Test
    void refusesABrokenDownVehicle() {
        saveClio(VehicleState.BROKEN_DOWN);

        assertThrows(VehicleUnavailableException.class, () -> service.create(ALICE, CLIO, period(5, 8)));
    }

    @Test
    void refusesAnOverlappingPeriod() {
        service.create(ALICE, CLIO, period(5, 8));

        assertThrows(VehicleUnavailableException.class, () -> service.create(ALICE, CLIO, period(8, 12)));
    }

    @Test
    void acceptsAPeriodFreedByACancellation() {
        Contract contract = service.create(ALICE, CLIO, period(5, 8));
        service.cancel(contract.getId());

        assertEquals(ContractState.PENDING, service.create(ALICE, CLIO, period(5, 8)).getState());
    }

    @Test
    void refusesToRentTodayAVehicleThatShouldHaveBeenReturnedYesterday() {
        saveContract(period(-5, -1), ContractState.LATE);

        assertThrows(VehicleUnavailableException.class, () -> service.create(ALICE, CLIO, period(0, 2)));
    }

    @Test
    void startsOnlyTheContractsWhoseStartDateIsReached() {
        Contract due = service.create(ALICE, CLIO, period(0, 3));
        Contract future = service.create(ALICE, CLIO, period(4, 6));

        List<Contract> processed = service.startDueContracts();

        assertEquals(1, processed.size());
        assertEquals(ContractState.IN_PROGRESS, stateOf(due));
        assertEquals(ContractState.PENDING, stateOf(future));
        assertEquals(VehicleState.RENTED, clioState());
    }

    @Test
    void marksLateOnlyAfterTheEndDate() {
        Contract contract = saveContract(period(-5, 0), ContractState.IN_PROGRESS);

        assertTrue(service.checkLateContracts().isEmpty());
        assertEquals(1, serviceOn(TODAY.plusDays(1)).checkLateContracts().size());
        assertEquals(ContractState.LATE, stateOf(contract));
    }

    @Test
    void cancelsTheNextContractWhenTheVehicleIsNotReturned() {
        saveClio(VehicleState.RENTED);
        Contract late = saveContract(period(-5, -1), ContractState.LATE);
        Contract next = saveContract(period(1, 4), ContractState.PENDING);

        service.startDueContracts();
        assertEquals(ContractState.PENDING, stateOf(next));

        serviceOn(TODAY.plusDays(1)).startDueContracts();
        assertEquals(ContractState.CANCELLED, stateOf(next));
        assertEquals(ContractState.LATE, stateOf(late));
    }

    @Test
    void announcesEachCancellationWithItsReason() {
        saveClio(VehicleState.RENTED);
        saveContract(period(-5, -1), ContractState.LATE);
        Contract next = saveContract(period(1, 4), ContractState.PENDING);
        Contract cancelledByAlice = service.create(ALICE, CLIO, period(8, 10));

        service.cancel(cancelledByAlice.getId());
        serviceOn(TODAY.plusDays(1)).startDueContracts();

        assertEquals(List.of(
                new ContractCancelledEvent(cancelledByAlice.getId(), ALICE, CLIO,
                        ContractCancelledEvent.Reason.CUSTOMER_REQUEST),
                new ContractCancelledEvent(next.getId(), ALICE, CLIO,
                        ContractCancelledEvent.Reason.VEHICLE_NOT_RETURNED)), events.events(ContractCancelledEvent.class));
    }

    @Test
    void confirmsEachNewReservation() {
        Contract contract = service.create(ALICE, CLIO, period(5, 8));

        assertEquals(List.of(new ContractConfirmedEvent(contract.getId(), ALICE, CLIO,
                TODAY.plusDays(5), TODAY.plusDays(8))), events.events(ContractConfirmedEvent.class));
    }

    @Test
    void remindsTheCustomerOnlyOnceTheContractIsLate() {
        Contract contract = saveContract(period(-5, 0), ContractState.IN_PROGRESS);

        service.checkLateContracts();
        assertTrue(events.events(ContractLateEvent.class).isEmpty());

        serviceOn(TODAY.plusDays(1)).checkLateContracts();
        assertEquals(List.of(new ContractLateEvent(contract.getId(), ALICE, CLIO, TODAY)),
                events.events(ContractLateEvent.class));
    }

    @Test
    void returningTheVehicleInTimeSavesTheNextContract() {
        saveClio(VehicleState.RENTED);
        Contract late = saveContract(period(-5, -1), ContractState.LATE);
        Contract next = saveContract(period(1, 4), ContractState.PENDING);

        service.returnVehicle(late.getId());
        serviceOn(TODAY.plusDays(1)).startDueContracts();

        assertEquals(ContractState.COMPLETED, stateOf(late));
        assertEquals(ContractState.IN_PROGRESS, stateOf(next));
    }

    @Test
    void aVehicleBrokenDuringTheRentalStaysBrokenOnceReturned() {
        saveClio(VehicleState.BROKEN_DOWN);
        Contract contract = saveContract(period(-2, 2), ContractState.IN_PROGRESS);

        service.returnVehicle(contract.getId());

        assertEquals(VehicleState.BROKEN_DOWN, clioState());
    }

    @Test
    void listsTheContractsOfOneCustomer() {
        customers.save(new Customer("Petit", "Bruno", LocalDate.of(1985, 9, 30), "LICENSE-2", "Douai"));
        Contract alices = service.create(ALICE, CLIO, period(5, 8));
        service.create(2L, CLIO, period(10, 12));

        assertEquals(List.of(alices.getId()), service.findByCustomer(ALICE).stream().map(Contract::getId).toList());
    }

    @Test
    void refusesToListTheContractsOfAnUnknownCustomerOrVehicle() {
        assertThrows(CustomerNotFoundException.class, () -> service.findByCustomer(99L));
        assertThrows(VehicleNotFoundException.class, () -> service.findByVehicle("ZZ-999-ZZ"));
    }

    @Test
    void refusesToCancelAContractInProgress() {
        Contract contract = saveContract(period(-2, 2), ContractState.IN_PROGRESS);

        assertThrows(InvalidStateTransitionException.class, () -> service.cancel(contract.getId()));
    }

    private ContractService serviceOn(LocalDate date) {
        Clock clock = Clock.fixed(date.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        return new ContractService(contracts, customers, vehicles, events, clock);
    }

    private Contract saveContract(Period period, ContractState state) {
        return contracts.save(new Contract(null, ALICE, CLIO, period, state));
    }

    private void saveClio(VehicleState state) {
        vehicles.save(new Vehicle(CLIO, "Renault", "Clio", "Essence", "Rouge", LocalDate.of(2023, 3, 1), state));
    }

    private ContractState stateOf(Contract contract) {
        return contracts.findById(contract.getId()).orElseThrow().getState();
    }

    private VehicleState clioState() {
        return vehicles.findByRegistrationNumber(CLIO).orElseThrow().getState();
    }

    private static Period period(int startOffset, int endOffset) {
        return new Period(TODAY.plusDays(startOffset), TODAY.plusDays(endOffset));
    }
}
