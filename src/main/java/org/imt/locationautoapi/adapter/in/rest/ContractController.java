package org.imt.locationautoapi.adapter.in.rest;

import org.imt.locationautoapi.adapter.in.rest.dto.ContractRequest;
import org.imt.locationautoapi.adapter.in.rest.dto.ContractResponse;
import org.imt.locationautoapi.adapter.in.rest.dto.ContractStateRequest;
import org.imt.locationautoapi.adapter.in.rest.mapper.ContractRestMapper;
import org.imt.locationautoapi.adapter.in.rest.mapper.RegistrationNumberFormat;
import org.imt.locationautoapi.domain.model.Contract;
import org.imt.locationautoapi.domain.port.in.CancelContractUseCase;
import org.imt.locationautoapi.domain.port.in.CreateContractUseCase;
import org.imt.locationautoapi.domain.port.in.FindContractUseCase;
import org.imt.locationautoapi.domain.port.in.ReturnVehicleUseCase;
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
@RequestMapping(ApiPaths.CONTRACTS)
@Transactional
public class ContractController {

    private final CreateContractUseCase createContractUseCase;
    private final FindContractUseCase findContractUseCase;
    private final CancelContractUseCase cancelContractUseCase;
    private final ReturnVehicleUseCase returnVehicleUseCase;
    private final ContractRestMapper mapper;

    public ContractController(CreateContractUseCase createContractUseCase, FindContractUseCase findContractUseCase,
                              CancelContractUseCase cancelContractUseCase, ReturnVehicleUseCase returnVehicleUseCase,
                              ContractRestMapper mapper) {
        this.createContractUseCase = createContractUseCase;
        this.findContractUseCase = findContractUseCase;
        this.cancelContractUseCase = cancelContractUseCase;
        this.returnVehicleUseCase = returnVehicleUseCase;
        this.mapper = mapper;
    }

    @GetMapping
    public List<ContractResponse> findAll() {
        return findContractUseCase.findAll().stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    public ContractResponse findById(@PathVariable Long id) {
        return mapper.toResponse(findContractUseCase.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContractResponse create(@Valid @RequestBody ContractRequest request) {
        Contract contract = createContractUseCase.create(
                request.customerId(),
                RegistrationNumberFormat.normalize(request.registrationNumber()),
                mapper.toPeriod(request));
        return mapper.toResponse(contract);
    }

    @PatchMapping("/{id}")
    public ContractResponse changeState(@PathVariable Long id, @Valid @RequestBody ContractStateRequest request) {
        Contract contract = "CANCELLED".equals(request.state())
                ? cancelContractUseCase.cancel(id)
                : returnVehicleUseCase.returnVehicle(id);
        return mapper.toResponse(contract);
    }
}
