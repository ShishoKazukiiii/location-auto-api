package org.imt.locationautoapi.domain.port.out;

import org.imt.locationautoapi.domain.model.Contract;
import org.imt.locationautoapi.domain.model.ContractState;

import java.util.List;
import java.util.Optional;

public interface ContractRepository {

    Optional<Contract> findById(Long id);

    List<Contract> findAll();

    List<Contract> findByCustomerId(Long customerId);

    List<Contract> findByRegistrationNumber(String registrationNumber);

    List<Contract> findByState(ContractState state);

    Contract save(Contract contract);
}
