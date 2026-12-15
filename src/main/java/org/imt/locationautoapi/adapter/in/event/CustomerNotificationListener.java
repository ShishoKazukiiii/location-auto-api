package org.imt.locationautoapi.adapter.in.event;

import org.imt.locationautoapi.domain.event.ContractCancelledEvent;
import org.imt.locationautoapi.domain.event.ContractConfirmedEvent;
import org.imt.locationautoapi.domain.event.ContractLateEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.Map;

@Component
public class CustomerNotificationListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(CustomerNotificationListener.class);

    private static final Map<ContractCancelledEvent.Reason, String> EXPLANATIONS = Map.of(
            ContractCancelledEvent.Reason.CUSTOMER_REQUEST, "à votre demande",
            ContractCancelledEvent.Reason.VEHICLE_BROKEN_DOWN, "le véhicule est en panne",
            ContractCancelledEvent.Reason.VEHICLE_NOT_RETURNED, "le véhicule n'a pas été rendu à temps");

    @Async
    @TransactionalEventListener
    public void confirmReservation(ContractConfirmedEvent event) {
        LOGGER.info("Notification au client n°{} : votre réservation n°{} sur {} du {} au {} est confirmée.",
                event.customerId(), event.contractId(), event.registrationNumber(), event.startDate(),
                event.endDate());
    }

    @Async
    @TransactionalEventListener
    public void remindLateReturn(ContractLateEvent event) {
        LOGGER.info("Notification au client n°{} : le véhicule {} du contrat n°{} devait être rendu le {}.",
                event.customerId(), event.registrationNumber(), event.contractId(), event.endDate());
    }

    @Async
    @TransactionalEventListener
    public void notifyCancellation(ContractCancelledEvent event) {
        LOGGER.info("Notification au client n°{} : votre contrat n°{} sur {} est annulé, {}.",
                event.customerId(), event.contractId(), event.registrationNumber(), EXPLANATIONS.get(event.reason()));
    }
}
