package org.imt.locationautoapi.domain.port.in;

import org.imt.locationautoapi.domain.model.Contract;

import java.util.List;

public interface StartDueContractsUseCase {

    List<Contract> startDueContracts();
}
