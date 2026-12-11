package org.imt.locationautoapi.domain.port.in;

import org.imt.locationautoapi.domain.model.Contract;
import org.imt.locationautoapi.domain.model.Period;

public interface CreateContractUseCase {

    Contract create(Long customerId, String registrationNumber, Period period);
}
