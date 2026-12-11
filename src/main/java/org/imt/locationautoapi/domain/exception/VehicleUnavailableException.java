package org.imt.locationautoapi.domain.exception;

public class VehicleUnavailableException extends DomainException {

    private VehicleUnavailableException(String message) {
        super(message);
    }

    public static VehicleUnavailableException brokenDown(String registrationNumber) {
        return new VehicleUnavailableException(
                "Le véhicule " + registrationNumber + " est en panne : il ne peut pas être loué.");
    }

    public static VehicleUnavailableException alreadyRented(String registrationNumber) {
        return new VehicleUnavailableException(
                "Le véhicule " + registrationNumber + " est déjà loué sur cette période.");
    }

    public static VehicleUnavailableException notAvailable(String registrationNumber) {
        return new VehicleUnavailableException(
                "Le véhicule " + registrationNumber + " n'est pas disponible.");
    }
}
