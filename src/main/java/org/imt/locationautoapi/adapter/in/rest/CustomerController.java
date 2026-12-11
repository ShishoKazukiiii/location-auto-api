package org.imt.locationautoapi.adapter.in.rest;

import org.imt.locationautoapi.adapter.in.rest.dto.CustomerRequest;
import org.imt.locationautoapi.adapter.in.rest.dto.CustomerResponse;
import org.imt.locationautoapi.adapter.in.rest.mapper.CustomerRestMapper;
import org.imt.locationautoapi.domain.port.in.CreateCustomerUseCase;
import org.imt.locationautoapi.domain.port.in.FindCustomerUseCase;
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
@RequestMapping("/api/v1/customers")
@Transactional
public class CustomerController {

    private final CreateCustomerUseCase createCustomerUseCase;
    private final FindCustomerUseCase findCustomerUseCase;
    private final CustomerRestMapper mapper;

    public CustomerController(CreateCustomerUseCase createCustomerUseCase, FindCustomerUseCase findCustomerUseCase,
                              CustomerRestMapper mapper) {
        this.createCustomerUseCase = createCustomerUseCase;
        this.findCustomerUseCase = findCustomerUseCase;
        this.mapper = mapper;
    }

    @GetMapping
    public List<CustomerResponse> findAll() {
        return findCustomerUseCase.findAll().stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    public CustomerResponse findById(@PathVariable Long id) {
        return mapper.toResponse(findCustomerUseCase.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerResponse create(@Valid @RequestBody CustomerRequest request) {
        return mapper.toResponse(createCustomerUseCase.create(mapper.toDomain(request)));
    }
}
