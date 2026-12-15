package org.imt.locationautoapi.domain.service;

import org.imt.locationautoapi.domain.event.ContractCancelledEvent;
import org.imt.locationautoapi.domain.port.out.ContractEventPublisher;

import java.util.ArrayList;
import java.util.List;

class RecordingEventPublisher implements ContractEventPublisher {

    private final List<ContractCancelledEvent> events = new ArrayList<>();

    @Override
    public void publish(ContractCancelledEvent event) {
        events.add(event);
    }

    List<ContractCancelledEvent> events() {
        return List.copyOf(events);
    }
}
