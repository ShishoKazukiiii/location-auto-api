package org.imt.locationautoapi.adapter.in.rest.mapper;

import org.imt.locationautoapi.adapter.in.rest.dto.CustomerRequest;
import org.imt.locationautoapi.adapter.in.rest.dto.CustomerResponse;
import org.imt.locationautoapi.domain.model.Customer;
import org.springframework.stereotype.Component;

@Component
public class CustomerRestMapper {

    public Customer toDomain(CustomerRequest request) {
        return new Customer(request.lastName().trim(), request.firstName().trim(), request.birthDate(),
                request.driverLicenseNumber().trim(), request.address().trim());
    }

    public CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(customer.id(), customer.lastName(), customer.firstName(), customer.birthDate(),
                customer.driverLicenseNumber(), customer.address());
    }
}
