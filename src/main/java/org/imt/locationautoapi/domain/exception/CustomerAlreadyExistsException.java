package org.imt.locationautoapi.domain.exception;

public class CustomerAlreadyExistsException extends DomainException {

    public CustomerAlreadyExistsException() {
        super("Un client existe déjà avec ce nom, ce prénom et cette date de naissance.");
    }
}
