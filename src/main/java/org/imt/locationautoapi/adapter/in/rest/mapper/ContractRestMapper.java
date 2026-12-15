package org.imt.locationautoapi.adapter.in.rest.mapper;

import org.imt.locationautoapi.adapter.in.rest.ApiPaths;
import org.imt.locationautoapi.adapter.in.rest.dto.ContractRequest;
import org.imt.locationautoapi.adapter.in.rest.dto.ContractResponse;
import org.imt.locationautoapi.domain.model.Contract;
import org.imt.locationautoapi.domain.model.Period;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class ContractRestMapper {

    public Period toPeriod(ContractRequest request) {
        return new Period(request.startDate(), request.endDate());
    }

    public ContractResponse toResponse(Contract contract) {
        return new ContractResponse(contract.getId(), contract.getCustomerId(), contract.getRegistrationNumber(),
                contract.getPeriod().startDate(), contract.getPeriod().endDate(), contract.getState().name(),
                links(contract));
    }

    private static Map<String, String> links(Contract contract) {
        Map<String, String> links = new LinkedHashMap<>();
        links.put("self", ApiPaths.CONTRACTS + "/" + contract.getId());
        links.put("customer", ApiPaths.CUSTOMERS + "/" + contract.getCustomerId());
        links.put("vehicle", ApiPaths.VEHICLES + "/" + contract.getRegistrationNumber());
        return links;
    }
}
