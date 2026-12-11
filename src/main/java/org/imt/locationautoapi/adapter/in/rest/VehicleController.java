package org.imt.locationautoapi.adapter.in.rest;

import org.imt.locationautoapi.adapter.in.rest.dto.VehicleRequest;
import org.imt.locationautoapi.adapter.in.rest.dto.VehicleResponse;
import org.imt.locationautoapi.adapter.in.rest.mapper.RegistrationNumberFormat;
import org.imt.locationautoapi.adapter.in.rest.mapper.VehicleRestMapper;
import org.imt.locationautoapi.domain.port.in.CreateVehicleUseCase;
import org.imt.locationautoapi.domain.port.in.DeclareVehicleBrokenDownUseCase;
import org.imt.locationautoapi.domain.port.in.FindVehicleUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/vehicles")
@Transactional
public class VehicleController {

    private final CreateVehicleUseCase createVehicleUseCase;
    private final FindVehicleUseCase findVehicleUseCase;
    private final DeclareVehicleBrokenDownUseCase declareVehicleBrokenDownUseCase;
    private final VehicleRestMapper mapper;

    public VehicleController(CreateVehicleUseCase createVehicleUseCase, FindVehicleUseCase findVehicleUseCase,
                             DeclareVehicleBrokenDownUseCase declareVehicleBrokenDownUseCase,
                             VehicleRestMapper mapper) {
        this.createVehicleUseCase = createVehicleUseCase;
        this.findVehicleUseCase = findVehicleUseCase;
        this.declareVehicleBrokenDownUseCase = declareVehicleBrokenDownUseCase;
        this.mapper = mapper;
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

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehicleResponse create(@Valid @RequestBody VehicleRequest request) {
        return mapper.toResponse(createVehicleUseCase.create(mapper.toDomain(request)));
    }

    @PostMapping("/{registrationNumber}/breakdown")
    public VehicleResponse declareBrokenDown(@PathVariable String registrationNumber) {
        return mapper.toResponse(declareVehicleBrokenDownUseCase.declareBrokenDown(
                RegistrationNumberFormat.normalize(registrationNumber)));
    }
}
