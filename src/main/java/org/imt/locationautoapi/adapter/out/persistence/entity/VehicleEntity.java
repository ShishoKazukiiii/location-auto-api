package org.imt.locationautoapi.adapter.out.persistence.entity;

import org.imt.locationautoapi.domain.model.VehicleState;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "vehicles")
public class VehicleEntity {

    @Id
    private String registrationNumber;

    @Column(nullable = false)
    private String brand;

    @Column(nullable = false)
    private String model;

    @Column(nullable = false)
    private String engine;

    @Column(nullable = false)
    private String color;

    @Column(nullable = false)
    private LocalDate acquisitionDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VehicleState state;

    protected VehicleEntity() {
    }

    public VehicleEntity(String registrationNumber, String brand, String model, String engine, String color,
                         LocalDate acquisitionDate, VehicleState state) {
        this.registrationNumber = registrationNumber;
        this.brand = brand;
        this.model = model;
        this.engine = engine;
        this.color = color;
        this.acquisitionDate = acquisitionDate;
        this.state = state;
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
