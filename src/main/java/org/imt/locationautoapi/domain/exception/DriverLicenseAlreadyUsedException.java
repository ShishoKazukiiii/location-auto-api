package org.imt.locationautoapi.domain.exception;

public class DriverLicenseAlreadyUsedException extends DomainException {

    public DriverLicenseAlreadyUsedException(String driverLicenseNumber) {
        super("Le permis n°" + driverLicenseNumber + " est déjà utilisé par un autre client.");
    }
}
