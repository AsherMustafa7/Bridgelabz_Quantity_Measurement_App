package com.asher.quantitymeasurement.repository;

import com.asher.quantitymeasurement.entity.QuantityMeasurementHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuantityMeasurementHistoryJpaRepository
        extends JpaRepository<QuantityMeasurementHistoryEntity, Long> {
}