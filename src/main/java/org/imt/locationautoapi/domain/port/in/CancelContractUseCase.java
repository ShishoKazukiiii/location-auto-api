package org.imt.locationautoapi.domain.port.in;

import org.imt.locationautoapi.domain.model.Contract;

public interface CancelContractUseCase {

    Contract cancel(Long contractId);
}
