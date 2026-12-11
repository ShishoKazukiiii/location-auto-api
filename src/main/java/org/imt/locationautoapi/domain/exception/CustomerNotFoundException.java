package org.imt.locationautoapi.domain.exception;

public class CustomerNotFoundException extends NotFoundException {

    public CustomerNotFoundException(Long id) {
        super("Aucun client avec l'identifiant " + id + ".");
    }
}
