package org.imt.locationautoapi.demo;

import org.imt.locationautoapi.domain.model.Contract;
import org.imt.locationautoapi.domain.model.ContractState;
import org.imt.locationautoapi.domain.port.in.CheckLateContractsUseCase;
import org.imt.locationautoapi.domain.port.in.StartDueContractsUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/demo")
@Profile("demo")
public class DemoController {

    private final CheckLateContractsUseCase checkLateContractsUseCase;
    private final StartDueContractsUseCase startDueContractsUseCase;
    private final DemoClock clock;
    private final DemoDataLoader dataLoader;

    public DemoController(CheckLateContractsUseCase checkLateContractsUseCase,
                          StartDueContractsUseCase startDueContractsUseCase,
                          DemoClock clock, DemoDataLoader dataLoader) {
        this.checkLateContractsUseCase = checkLateContractsUseCase;
        this.startDueContractsUseCase = startDueContractsUseCase;
        this.clock = clock;
        this.dataLoader = dataLoader;
    }

    @PostMapping("/scheduler-runs")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public SchedulerReport runScheduler() {
        List<Contract> lateContracts = checkLateContractsUseCase.checkLateContracts();
        List<Contract> dueContracts = startDueContractsUseCase.startDueContracts();
        return new SchedulerReport(LocalDate.now(clock),
                idsInState(lateContracts, ContractState.LATE),
                idsInState(dueContracts, ContractState.IN_PROGRESS),
                idsInState(dueContracts, ContractState.CANCELLED));
    }

    @GetMapping("/clock")
    public ClockResponse currentDate() {
        return new ClockResponse(LocalDate.now(clock), clock.daysAhead());
    }

    @PatchMapping("/clock")
    public ClockResponse changeClock(@Valid @RequestBody ClockRequest request) {
        clock.setDaysAhead(request.daysAhead());
        return currentDate();
    }

    @PostMapping("/resets")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reset() {
        dataLoader.reload();
        clock.reset();
    }

    private static List<Long> idsInState(List<Contract> contracts, ContractState state) {
        return contracts.stream().filter(contract -> contract.getState() == state).map(Contract::getId).toList();
    }

    public record SchedulerReport(LocalDate today, List<Long> late, List<Long> started, List<Long> cancelled) {
    }

    public record ClockResponse(LocalDate today, int daysAhead) {
    }

    public record ClockRequest(@Min(0) @Max(60) int daysAhead) {
    }
}
