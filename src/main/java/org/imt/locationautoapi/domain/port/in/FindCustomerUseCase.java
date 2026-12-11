package org.imt.locationautoapi.domain.port.in;

import org.imt.locationautoapi.domain.model.Customer;

import java.util.List;

public interface FindCustomerUseCase {

    Customer findById(Long id);

    List<Customer> findAll();
}
