package org.imt.locationautoapi.domain.port.out;

import org.imt.locationautoapi.domain.model.Customer;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CustomerRepository {

    Optional<Customer> findById(Long id);

    List<Customer> findAll();

    boolean existsByIdentity(String lastName, String firstName, LocalDate birthDate);

    boolean existsByDriverLicenseNumber(String driverLicenseNumber);

    Customer save(Customer customer);
}
