package org.imt.locationautoapi.adapter.out.persistence;

import org.imt.locationautoapi.adapter.out.persistence.mapper.CustomerPersistenceMapper;
import org.imt.locationautoapi.adapter.out.persistence.repository.CustomerJpaRepository;
import org.imt.locationautoapi.domain.model.Customer;
import org.imt.locationautoapi.domain.port.out.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Component
public class CustomerPersistenceAdapter implements CustomerRepository {

    private static final Logger LOGGER = LoggerFactory.getLogger(CustomerPersistenceAdapter.class);

    private final CustomerJpaRepository customerJpaRepository;
    private final CustomerPersistenceMapper mapper;

    public CustomerPersistenceAdapter(CustomerJpaRepository customerJpaRepository, CustomerPersistenceMapper mapper) {
        this.customerJpaRepository = customerJpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<Customer> findById(Long id) {
        return customerJpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Customer> findAll() {
        return customerJpaRepository.findAll(Sort.by("id")).stream().map(mapper::toDomain).toList();
    }

    @Override
    public boolean existsByIdentity(String lastName, String firstName, LocalDate birthDate) {
        return customerJpaRepository.existsByLastNameIgnoreCaseAndFirstNameIgnoreCaseAndBirthDate(
                lastName, firstName, birthDate);
    }

    @Override
    public boolean existsByDriverLicenseNumber(String driverLicenseNumber) {
        return customerJpaRepository.existsByDriverLicenseNumber(driverLicenseNumber);
    }

    @Override
    public Customer save(Customer customer) {
        Customer saved = mapper.toDomain(customerJpaRepository.save(mapper.toEntity(customer)));
        LOGGER.info("Enregistrement en base : client n°{}", saved.id());
        return saved;
    }
}
