package org.imt.locationautoapi.domain.service;

import org.imt.locationautoapi.domain.exception.CustomerAlreadyExistsException;
import org.imt.locationautoapi.domain.exception.CustomerNotFoundException;
import org.imt.locationautoapi.domain.exception.DriverLicenseAlreadyUsedException;
import org.imt.locationautoapi.domain.model.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CustomerServiceTest {

    private static final LocalDate BIRTH_DATE = LocalDate.of(1990, 4, 12);

    private final CustomerService service = new CustomerService(new InMemoryCustomerRepository());

    @BeforeEach
    void createAlice() {
        service.create(new Customer("Martin", "Alice", BIRTH_DATE, "LICENSE-1", "Lille"));
    }

    @Test
    void refusesTheSameIdentityTwice() {
        Customer duplicate = new Customer("MARTIN", "alice", BIRTH_DATE, "LICENSE-2", "Douai");

        assertThrows(CustomerAlreadyExistsException.class, () -> service.create(duplicate));
    }

    @Test
    void refusesADriverLicenseAlreadyUsed() {
        Customer other = new Customer("Petit", "Bruno", BIRTH_DATE, "LICENSE-1", "Douai");

        assertThrows(DriverLicenseAlreadyUsedException.class, () -> service.create(other));
    }

    @Test
    void acceptsAHomonymBornAnotherDay() {
        service.create(new Customer("Martin", "Alice", BIRTH_DATE.plusDays(1), "LICENSE-2", "Douai"));

        assertEquals(2, service.findAll().size());
    }

    @Test
    void failsWhenTheCustomerDoesNotExist() {
        assertThrows(CustomerNotFoundException.class, () -> service.findById(99L));
    }
}
