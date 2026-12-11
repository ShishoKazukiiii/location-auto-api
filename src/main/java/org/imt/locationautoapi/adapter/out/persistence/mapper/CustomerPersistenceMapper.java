package org.imt.locationautoapi.adapter.out.persistence.mapper;

import org.imt.locationautoapi.adapter.out.persistence.entity.CustomerEntity;
import org.imt.locationautoapi.domain.model.Customer;
import org.springframework.stereotype.Component;

@Component
public class CustomerPersistenceMapper {

    public CustomerEntity toEntity(Customer customer) {
        return new CustomerEntity(customer.id(), customer.lastName(), customer.firstName(), customer.birthDate(),
                customer.driverLicenseNumber(), customer.address());
    }

    public Customer toDomain(CustomerEntity entity) {
        return new Customer(entity.getId(), entity.getLastName(), entity.getFirstName(), entity.getBirthDate(),
                entity.getDriverLicenseNumber(), entity.getAddress());
    }
}
