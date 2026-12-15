package org.imt.locationautoapi.domain.event;

public record ContractCancelledEvent(Long contractId, Long customerId, String registrationNumber, Reason reason)
        implements ContractEvent {

    public enum Reason {
        CUSTOMER_REQUEST,
        VEHICLE_BROKEN_DOWN,
        VEHICLE_NOT_RETURNED
    }
}
