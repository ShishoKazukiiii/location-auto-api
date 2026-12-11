package org.imt.locationautoapi.domain.exception;

public class ContractNotFoundException extends NotFoundException {

    public ContractNotFoundException(Long id) {
        super("Aucun contrat n°" + id + ".");
    }
}
