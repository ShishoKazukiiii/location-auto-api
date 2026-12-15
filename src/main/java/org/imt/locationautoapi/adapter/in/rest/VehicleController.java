package org.imt.locationautoapi.adapter.in.rest;

import org.imt.locationautoapi.adapter.in.rest.dto.ContractResponse;
import org.imt.locationautoapi.adapter.in.rest.dto.VehicleRequest;
import org.imt.locationautoapi.adapter.in.rest.dto.VehicleResponse;
import org.imt.locationautoapi.adapter.in.rest.dto.VehicleStateRequest;
import org.imt.locationautoapi.adapter.in.rest.mapper.ContractRestMapper;
import org.imt.locationautoapi.adapter.in.rest.mapper.RegistrationNumberFormat;
import org.imt.locationautoapi.adapter.in.rest.mapper.VehicleRestMapper;
import org.imt.locationautoapi.domain.port.in.CreateVehicleUseCase;
import org.imt.locationautoapi.domain.port.in.DeclareVehicleBrokenDownUseCase;
import org.imt.locationautoapi.domain.port.in.FindContractUseCase;
import org.imt.locationautoapi.domain.port.in.FindVehicleUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(ApiPaths.VEHICLES)
@Transactional
public class VehicleController {

    private final CreateVehicleUseCase createVehicleUseCase;
    private final FindVehicleUseCase findVehicleUseCase;
    private final DeclareVehicleBrokenDownUseCase declareVehicleBrokenDownUseCase;
    private final FindContractUseCase findContractUseCase;
    private final VehicleRestMapper mapper;
    private final ContractRestMapper contractMapper;

    public VehicleController(CreateVehicleUseCase createVehicleUseCase, FindVehicleUseCase findVehicleUseCase,
                             DeclareVehicleBrokenDownUseCase declareVehicleBrokenDownUseCase,
                             FindContractUseCase findContractUseCase, VehicleRestMapper mapper,
                             ContractRestMapper contractMapper) {
        this.createVehicleUseCase = createVehicleUseCase;
        this.findVehicleUseCase = findVehicleUseCase;
        this.declareVehicleBrokenDownUseCase = declareVehicleBrokenDownUseCase;
        this.findContractUseCase = findContractUseCase;
        this.mapper = mapper;
        this.contractMapper = contractMapper;
    }

    @GetMapping
    public List<VehicleResponse> findAll() {
        return findVehicleUseCase.findAll().stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/{registrationNumber}")
    public VehicleResponse findByRegistrationNumber(@PathVariable String registrationNumber) {
        return mapper.toResponse(findVehicleUseCase.findByRegistrationNumber(
                RegistrationNumberFormat.normalize(registrationNumber)));
    }

    @GetMapping("/{registrationNumber}/contracts")
    public List<ContractResponse> findContracts(@PathVariable String registrationNumber) {
        return findContractUseCase.findByVehicle(RegistrationNumberFormat.normalize(registrationNumber)).stream()
                .map(contractMapper::toResponse)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehicleResponse create(@Valid @RequestBody VehicleRequest request) {
        return mapper.toResponse(createVehicleUseCase.create(mapper.toDomain(request)));
    }

    @PatchMapping("/{registrationNumber}")
    public VehicleResponse changeState(@PathVariable String registrationNumber,
                                       @Valid @RequestBody VehicleStateRequest request) {
        return mapper.toResponse(declareVehicleBrokenDownUseCase.declareBrokenDown(
                RegistrationNumberFormat.normalize(registrationNumber)));
    }
}
