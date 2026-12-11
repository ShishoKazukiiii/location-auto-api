package org.imt.locationautoapi.domain.service;

import org.imt.locationautoapi.domain.model.Customer;
import org.imt.locationautoapi.domain.port.out.CustomerRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

class InMemoryCustomerRepository implements CustomerRepository {

    private final List<Customer> customers = new ArrayList<>();

    @Override
    public Optional<Customer> findById(Long id) {
        return customers.stream().filter(customer -> customer.id().equals(id)).findFirst();
    }

    @Override
    public List<Customer> findAll() {
        return List.copyOf(customers);
    }

    @Override
    public boolean existsByIdentity(String lastName, String firstName, LocalDate birthDate) {
        return customers.stream().anyMatch(customer -> customer.lastName().equalsIgnoreCase(lastName)
                && customer.firstName().equalsIgnoreCase(firstName)
                && customer.birthDate().equals(birthDate));
    }

    @Override
    public boolean existsByDriverLicenseNumber(String driverLicenseNumber) {
        return customers.stream().anyMatch(customer -> customer.driverLicenseNumber().equals(driverLicenseNumber));
    }

    @Override
    public Customer save(Customer customer) {
        Customer saved = new Customer(customers.size() + 1L, customer.lastName(), customer.firstName(),
                customer.birthDate(), customer.driverLicenseNumber(), customer.address());
        customers.add(saved);
        return saved;
    }
}
