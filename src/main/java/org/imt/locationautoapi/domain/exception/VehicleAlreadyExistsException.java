package org.imt.locationautoapi.domain.exception;

public class VehicleAlreadyExistsException extends DomainException {

    public VehicleAlreadyExistsException(String registrationNumber) {
        super("Un véhicule existe déjà avec l'immatriculation " + registrationNumber + ".");
    }
}
