package org.imt.locationautoapi.application;

import org.imt.locationautoapi.domain.port.out.ContractRepository;
import org.imt.locationautoapi.domain.port.out.CustomerRepository;
import org.imt.locationautoapi.domain.port.out.VehicleRepository;
import org.imt.locationautoapi.domain.service.ContractService;
import org.imt.locationautoapi.domain.service.CustomerService;
import org.imt.locationautoapi.domain.service.VehicleService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.time.Clock;

@Configuration
public class DomainConfiguration {

    @Bean
    CustomerService customerService(CustomerRepository customerRepository) {
        return new CustomerService(customerRepository);
    }

    @Bean
    VehicleService vehicleService(VehicleRepository vehicleRepository, ContractRepository contractRepository) {
        return new VehicleService(vehicleRepository, contractRepository);
    }

    @Bean
    ContractService contractService(ContractRepository contractRepository, CustomerRepository customerRepository,
                                    VehicleRepository vehicleRepository, Clock clock) {
        return new ContractService(contractRepository, customerRepository, vehicleRepository, clock);
    }

    @Bean
    @Profile("!demo")
    Clock systemClock() {
        return Clock.systemDefaultZone();
    }
}
