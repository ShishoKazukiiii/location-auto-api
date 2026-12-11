package org.imt.locationautoapi.adapter.out.persistence.mapper;

import org.imt.locationautoapi.adapter.out.persistence.entity.ContractEntity;
import org.imt.locationautoapi.domain.model.Contract;
import org.imt.locationautoapi.domain.model.Period;
import org.springframework.stereotype.Component;

@Component
public class ContractPersistenceMapper {

    public ContractEntity toEntity(Contract contract) {
        return new ContractEntity(contract.getId(), contract.getCustomerId(), contract.getRegistrationNumber(),
                contract.getPeriod().startDate(), contract.getPeriod().endDate(), contract.getState());
    }

    public Contract toDomain(ContractEntity entity) {
        return new Contract(entity.getId(), entity.getCustomerId(), entity.getRegistrationNumber(),
                new Period(entity.getStartDate(), entity.getEndDate()), entity.getState());
    }
}
