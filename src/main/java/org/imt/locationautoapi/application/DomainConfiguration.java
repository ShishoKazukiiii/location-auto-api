package org.imt.locationautoapi.application;

import org.imt.locationautoapi.domain.port.out.ContractEventPublisher;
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
    VehicleService vehicleService(VehicleRepository vehicleRepository, ContractRepository contractRepository,
                                  ContractEventPublisher eventPublisher) {
        return new VehicleService(vehicleRepository, contractRepository, eventPublisher);
    }

    @Bean
    ContractService contractService(ContractRepository contractRepository, CustomerRepository customerRepository,
                                    VehicleRepository vehicleRepository, ContractEventPublisher eventPublisher,
                                    Clock clock) {
        return new ContractService(contractRepository, customerRepository, vehicleRepository, eventPublisher,
                clock);
    }

    @Bean
    @Profile("!demo")
    Clock systemClock() {
        return Clock.systemDefaultZone();
    }
}
