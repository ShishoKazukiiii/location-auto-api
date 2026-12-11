package org.imt.locationautoapi.domain.port.in;

import org.imt.locationautoapi.domain.model.Customer;

public interface CreateCustomerUseCase {

    Customer create(Customer customer);
}
