package com.asher.quantitymeasurement.repository;

import com.asher.quantitymeasurement.entity.QuantityMeasurementEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuantityMeasurementJpaRepository
        extends JpaRepository<QuantityMeasurementEntity, Long> {

    List<QuantityMeasurementEntity>
    findAllByOrderByCreatedAtDesc();

    List<QuantityMeasurementEntity>
    findByOperationIgnoreCaseOrderByCreatedAtDesc(String operation);

    List<QuantityMeasurementEntity>
    findByThisMeasurementTypeIgnoreCaseOrderByCreatedAtDesc(
            String measurementType);

    List<QuantityMeasurementEntity>
    findByIsErrorTrueOrderByCreatedAtDesc();
}