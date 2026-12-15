package org.imt.locationautoapi.domain.service;

import org.imt.locationautoapi.domain.model.Contract;
import org.imt.locationautoapi.domain.model.ContractState;
import org.imt.locationautoapi.domain.port.out.ContractRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

class InMemoryContractRepository implements ContractRepository {

    private final Map<Long, Contract> contracts = new TreeMap<>();

    @Override
    public Optional<Contract> findById(Long id) {
        return Optional.ofNullable(contracts.get(id));
    }

    @Override
    public List<Contract> findAll() {
        return List.copyOf(contracts.values());
    }

    @Override
    public List<Contract> findByCustomerId(Long customerId) {
        return contracts.values().stream()
                .filter(contract -> contract.getCustomerId().equals(customerId))
                .toList();
    }

    @Override
    public List<Contract> findByRegistrationNumber(String registrationNumber) {
        return contracts.values().stream()
                .filter(contract -> contract.getRegistrationNumber().equals(registrationNumber))
                .toList();
    }

    @Override
    public List<Contract> findByState(ContractState state) {
        return contracts.values().stream()
                .filter(contract -> contract.getState() == state)
                .toList();
    }

    @Override
    public Contract save(Contract contract) {
        Long id = contract.getId() == null ? contracts.size() + 1L : contract.getId();
        Contract saved = new Contract(id, contract.getCustomerId(), contract.getRegistrationNumber(),
                contract.getPeriod(), contract.getState());
        contracts.put(id, saved);
        return saved;
    }
}
