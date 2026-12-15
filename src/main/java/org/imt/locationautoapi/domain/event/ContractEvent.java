package org.imt.locationautoapi.domain.event;

public sealed interface ContractEvent permits ContractConfirmedEvent, ContractLateEvent, ContractCancelledEvent {

    Long contractId();

    Long customerId();

    String registrationNumber();
}
