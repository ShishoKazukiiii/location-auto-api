package org.imt.locationautoapi.adapter.in.scheduler;

import org.imt.locationautoapi.domain.model.Contract;
import org.imt.locationautoapi.domain.port.in.CheckLateContractsUseCase;
import org.imt.locationautoapi.domain.port.in.StartDueContractsUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class ContractScheduler {

    private static final Logger LOGGER = LoggerFactory.getLogger(ContractScheduler.class);

    private final CheckLateContractsUseCase checkLateContractsUseCase;
    private final StartDueContractsUseCase startDueContractsUseCase;

    public ContractScheduler(CheckLateContractsUseCase checkLateContractsUseCase,
                             StartDueContractsUseCase startDueContractsUseCase) {
        this.checkLateContractsUseCase = checkLateContractsUseCase;
        this.startDueContractsUseCase = startDueContractsUseCase;
    }

    @Scheduled(cron = "${contracts.scheduler.cron}")
    @Transactional
    public void updateContracts() {
        List<Contract> lateContracts = checkLateContractsUseCase.checkLateContracts();
        List<Contract> dueContracts = startDueContractsUseCase.startDueContracts();
        LOGGER.info("{} contrat(s) en retard, {} contrat(s) démarré(s) ou annulé(s)",
                lateContracts.size(), dueContracts.size());
    }
}
