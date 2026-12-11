package org.imt.locationautoapi.domain.model;

import org.imt.locationautoapi.domain.exception.InvalidStateTransitionException;

import java.time.LocalDate;

public class Contract {

    private final Long id;
    private final Long customerId;
    private final String registrationNumber;
    private final Period period;
    private ContractState state;

    public Contract(Long customerId, String registrationNumber, Period period) {
        this(null, customerId, registrationNumber, period, ContractState.PENDING);
    }

    public Contract(Long id, Long customerId, String registrationNumber, Period period, ContractState state) {
        this.id = id;
        this.customerId = customerId;
        this.registrationNumber = registrationNumber;
        this.period = period;
        this.state = state;
    }

    public boolean isPending() {
        return state == ContractState.PENDING;
    }

    public boolean holdsVehicle() {
        return state == ContractState.IN_PROGRESS || state == ContractState.LATE;
    }

    public boolean occupiesVehicleDuring(Period requested, LocalDate today) {
        if (isPending()) {
            return period.overlaps(requested);
        }
        return holdsVehicle() && period.extendedTo(today).overlaps(requested);
    }

    public boolean isDueOn(LocalDate today) {
        return isPending() && period.hasStartedOn(today);
    }

    public boolean isOverdueOn(LocalDate today) {
        return state == ContractState.IN_PROGRESS && period.isOverOn(today);
    }

    public void start() {
        requireState(isPending(), "Seul un contrat en attente peut démarrer");
        state = ContractState.IN_PROGRESS;
    }

    public void cancel() {
        requireState(isPending(), "Seul un contrat en attente peut être annulé");
        state = ContractState.CANCELLED;
    }

    public void markLate() {
        requireState(state == ContractState.IN_PROGRESS, "Seul un contrat en cours peut passer en retard");
        state = ContractState.LATE;
    }

    public void complete() {
        requireState(holdsVehicle(), "Seul un contrat en cours ou en retard peut être terminé");
        state = ContractState.COMPLETED;
    }

    private void requireState(boolean allowed, String rule) {
        if (!allowed) {
            throw new InvalidStateTransitionException(rule + " (contrat n°" + id + " : " + state + ").");
        }
    }

    public Long getId() {
        return id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public Period getPeriod() {
        return period;
    }

    public ContractState getState() {
        return state;
    }
}
