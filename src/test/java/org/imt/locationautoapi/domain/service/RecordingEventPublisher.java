package org.imt.locationautoapi.domain.service;

import org.imt.locationautoapi.domain.event.ContractEvent;
import org.imt.locationautoapi.domain.port.out.ContractEventPublisher;

import java.util.ArrayList;
import java.util.List;

class RecordingEventPublisher implements ContractEventPublisher {

    private final List<ContractEvent> events = new ArrayList<>();

    @Override
    public void publish(ContractEvent event) {
        events.add(event);
    }

    <T extends ContractEvent> List<T> events(Class<T> type) {
        return events.stream().filter(type::isInstance).map(type::cast).toList();
    }
}
