package org.imt.locationautoapi.adapter.out.persistence.repository;

import org.imt.locationautoapi.adapter.out.persistence.entity.VehicleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VehicleJpaRepository extends JpaRepository<VehicleEntity, String> {
}
