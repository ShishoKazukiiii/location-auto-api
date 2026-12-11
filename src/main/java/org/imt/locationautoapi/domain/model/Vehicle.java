package org.imt.locationautoapi.domain.model;

import org.imt.locationautoapi.domain.exception.InvalidStateTransitionException;
import org.imt.locationautoapi.domain.exception.VehicleUnavailableException;

import java.time.LocalDate;

public class Vehicle {

    private final String registrationNumber;
    private final String brand;
    private final String model;
    private final String engine;
    private final String color;
    private final LocalDate acquisitionDate;
    private VehicleState state;

    public Vehicle(String registrationNumber, String brand, String model, String engine, String color,
                   LocalDate acquisitionDate) {
        this(registrationNumber, brand, model, engine, color, acquisitionDate, VehicleState.AVAILABLE);
    }

    public Vehicle(String registrationNumber, String brand, String model, String engine, String color,
                   LocalDate acquisitionDate, VehicleState state) {
        this.registrationNumber = registrationNumber;
        this.brand = brand;
        this.model = model;
        this.engine = engine;
        this.color = color;
        this.acquisitionDate = acquisitionDate;
        this.state = state;
    }

    public boolean isBrokenDown() {
        return state == VehicleState.BROKEN_DOWN;
    }

    public void rent() {
        if (state != VehicleState.AVAILABLE) {
            throw VehicleUnavailableException.notAvailable(registrationNumber);
        }
        state = VehicleState.RENTED;
    }

    public void giveBack() {
        if (state == VehicleState.RENTED) {
            state = VehicleState.AVAILABLE;
        }
    }

    public void declareBrokenDown() {
        if (isBrokenDown()) {
            throw new InvalidStateTransitionException(
                    "Le véhicule " + registrationNumber + " est déjà déclaré en panne.");
        }
        state = VehicleState.BROKEN_DOWN;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public String getBrand() {
        return brand;
    }

    public String getModel() {
        return model;
    }

    public String getEngine() {
        return engine;
    }

    public String getColor() {
        return color;
    }

    public LocalDate getAcquisitionDate() {
        return acquisitionDate;
    }

    public VehicleState getState() {
        return state;
    }
}
