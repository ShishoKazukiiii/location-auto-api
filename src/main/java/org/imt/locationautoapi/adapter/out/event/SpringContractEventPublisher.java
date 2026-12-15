package org.imt.locationautoapi.adapter.out.event;

import org.imt.locationautoapi.domain.event.ContractCancelledEvent;
import org.imt.locationautoapi.domain.port.out.ContractEventPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class SpringContractEventPublisher implements ContractEventPublisher {

    private static final Logger LOGGER = LoggerFactory.getLogger(SpringContractEventPublisher.class);

    private final ApplicationEventPublisher applicationEventPublisher;

    public SpringContractEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Override
    public void publish(ContractCancelledEvent event) {
        LOGGER.info("Événement publié : contrat n°{} annulé ({})", event.contractId(), event.reason());
        applicationEventPublisher.publishEvent(event);
    }
}
