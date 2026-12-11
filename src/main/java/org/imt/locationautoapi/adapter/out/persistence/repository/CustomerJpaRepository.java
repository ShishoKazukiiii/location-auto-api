package org.imt.locationautoapi.adapter.out.persistence.repository;

import org.imt.locationautoapi.adapter.out.persistence.entity.CustomerEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

public interface CustomerJpaRepository extends JpaRepository<CustomerEntity, Long> {

    boolean existsByLastNameIgnoreCaseAndFirstNameIgnoreCaseAndBirthDate(
            String lastName, String firstName, LocalDate birthDate);

    boolean existsByDriverLicenseNumber(String driverLicenseNumber);
}
