package org.imt.locationautoapi.domain.port.in;

import org.imt.locationautoapi.domain.model.Contract;

public interface ReturnVehicleUseCase {

    Contract returnVehicle(Long contractId);
}
