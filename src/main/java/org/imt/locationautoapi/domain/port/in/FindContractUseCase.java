package org.imt.locationautoapi.domain.port.in;

import org.imt.locationautoapi.domain.model.Contract;

import java.util.List;

public interface FindContractUseCase {

    Contract findById(Long id);

    List<Contract> findAll();

    List<Contract> findByCustomer(Long customerId);

    List<Contract> findByVehicle(String registrationNumber);
}
