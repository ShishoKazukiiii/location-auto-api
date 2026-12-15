package org.imt.locationautoapi.adapter.out.persistence;

import org.imt.locationautoapi.adapter.out.persistence.mapper.ContractPersistenceMapper;
import org.imt.locationautoapi.adapter.out.persistence.repository.ContractJpaRepository;
import org.imt.locationautoapi.domain.model.Contract;
import org.imt.locationautoapi.domain.model.ContractState;
import org.imt.locationautoapi.domain.port.out.ContractRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class ContractPersistenceAdapter implements ContractRepository {

    private static final Logger LOGGER = LoggerFactory.getLogger(ContractPersistenceAdapter.class);

    private final ContractJpaRepository contractJpaRepository;
    private final ContractPersistenceMapper mapper;

    public ContractPersistenceAdapter(ContractJpaRepository contractJpaRepository, ContractPersistenceMapper mapper) {
        this.contractJpaRepository = contractJpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<Contract> findById(Long id) {
        return contractJpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Contract> findAll() {
        return contractJpaRepository.findAll(Sort.by("id")).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Contract> findByCustomerId(Long customerId) {
        return contractJpaRepository.findByCustomerIdOrderById(customerId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Contract> findByRegistrationNumber(String registrationNumber) {
        return contractJpaRepository.findByRegistrationNumber(registrationNumber).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Contract> findByState(ContractState state) {
        return contractJpaRepository.findByState(state).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Contract save(Contract contract) {
        Contract saved = mapper.toDomain(contractJpaRepository.save(mapper.toEntity(contract)));
        LOGGER.info("Enregistrement en base : contrat n°{} ({})", saved.getId(), saved.getState());
        return saved;
    }
}
