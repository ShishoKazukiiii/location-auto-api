package org.imt.locationautoapi.adapter.out.persistence.repository;

import org.imt.locationautoapi.adapter.out.persistence.entity.ContractEntity;
import org.imt.locationautoapi.domain.model.ContractState;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ContractJpaRepository extends JpaRepository<ContractEntity, Long> {

    List<ContractEntity> findByCustomerIdOrderById(Long customerId);

    List<ContractEntity> findByRegistrationNumber(String registrationNumber);

    List<ContractEntity> findByState(ContractState state);
}
