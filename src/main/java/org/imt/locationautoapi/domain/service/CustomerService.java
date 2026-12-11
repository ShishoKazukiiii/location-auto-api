package org.imt.locationautoapi.domain.service;

import org.imt.locationautoapi.domain.exception.CustomerAlreadyExistsException;
import org.imt.locationautoapi.domain.exception.CustomerNotFoundException;
import org.imt.locationautoapi.domain.exception.DriverLicenseAlreadyUsedException;
import org.imt.locationautoapi.domain.model.Customer;
import org.imt.locationautoapi.domain.port.in.CreateCustomerUseCase;
import org.imt.locationautoapi.domain.port.in.FindCustomerUseCase;
import org.imt.locationautoapi.domain.port.out.CustomerRepository;

import java.util.List;

public class CustomerService implements CreateCustomerUseCase, FindCustomerUseCase {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public Customer create(Customer customer) {
        if (customerRepository.existsByIdentity(customer.lastName(), customer.firstName(), customer.birthDate())) {
            throw new CustomerAlreadyExistsException();
        }
        if (customerRepository.existsByDriverLicenseNumber(customer.driverLicenseNumber())) {
            throw new DriverLicenseAlreadyUsedException(customer.driverLicenseNumber());
        }
        return customerRepository.save(customer);
    }

    @Override
    public Customer findById(Long id) {
        return customerRepository.findById(id).orElseThrow(() -> new CustomerNotFoundException(id));
    }

    @Override
    public List<Customer> findAll() {
        return customerRepository.findAll();
    }
}
