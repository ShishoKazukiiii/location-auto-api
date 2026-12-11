package org.imt.locationautoapi.domain.port.in;

import org.imt.locationautoapi.domain.model.Vehicle;

public interface DeclareVehicleBrokenDownUseCase {

    Vehicle declareBrokenDown(String registrationNumber);
}
