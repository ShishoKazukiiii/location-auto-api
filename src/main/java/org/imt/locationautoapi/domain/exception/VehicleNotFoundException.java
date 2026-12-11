package org.imt.locationautoapi.domain.exception;

public class VehicleNotFoundException extends NotFoundException {

    public VehicleNotFoundException(String registrationNumber) {
        super("Aucun véhicule avec l'immatriculation " + registrationNumber + ".");
    }
}
