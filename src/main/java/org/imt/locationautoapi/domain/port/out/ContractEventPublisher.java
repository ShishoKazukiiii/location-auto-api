package org.imt.locationautoapi.domain.port.out;

import org.imt.locationautoapi.domain.event.ContractEvent;

public interface ContractEventPublisher {

    void publish(ContractEvent event);
}
