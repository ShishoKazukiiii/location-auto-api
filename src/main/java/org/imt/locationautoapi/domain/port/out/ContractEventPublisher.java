package org.imt.locationautoapi.domain.port.out;

import org.imt.locationautoapi.domain.event.ContractCancelledEvent;

public interface ContractEventPublisher {

    void publish(ContractCancelledEvent event);
}
