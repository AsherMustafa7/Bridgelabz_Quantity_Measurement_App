package com.asher.quantitymeasurement.repository;

import com.asher.quantitymeasurement.entity.QuantityMeasurementEntity;
import com.asher.quantitymeasurement.entity.QuantityMeasurementHistoryEntity;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
@Transactional
public class QuantityMeasurementJpaRepositoryAdapter
        implements IQuantityMeasurementRepository {

    private final QuantityMeasurementJpaRepository measurementRepository;
    private final QuantityMeasurementHistoryJpaRepository historyRepository;

    public QuantityMeasurementJpaRepositoryAdapter(
            QuantityMeasurementJpaRepository measurementRepository,
            QuantityMeasurementHistoryJpaRepository historyRepository) {

        this.measurementRepository = measurementRepository;
        this.historyRepository = historyRepository;
    }

    @Override
    public void save(QuantityMeasurementEntity entity) {

        if (entity == null) {
            throw new IllegalArgumentException(
                    "Measurement entity cannot be null.");
        }

        // Persist the measurement first to obtain its generated ID.
        QuantityMeasurementEntity savedMeasurement =
                measurementRepository.saveAndFlush(entity);

        // Persist its history record in the same transaction.
        QuantityMeasurementHistoryEntity history =
                new QuantityMeasurementHistoryEntity(
                        savedMeasurement.getId(),
                        savedMeasurement.getOperation()
                );

        historyRepository.save(history);
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuantityMeasurementEntity> getAllMeasurements() {
        return measurementRepository.findAllByOrderByCreatedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuantityMeasurementEntity> getMeasurementsByOperation(
            String operation) {

        if (operation == null || operation.isBlank()) {
            throw new IllegalArgumentException(
                    "Operation cannot be null or blank.");
        }

        return measurementRepository
                .findByOperationIgnoreCaseOrderByCreatedAtDesc(
                        operation.trim());
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuantityMeasurementEntity> getMeasurementsByType(
            String measurementType) {

        if (measurementType == null || measurementType.isBlank()) {
            throw new IllegalArgumentException(
                    "Measurement type cannot be null or blank.");
        }

        return measurementRepository
                .findByThisMeasurementTypeIgnoreCaseOrderByCreatedAtDesc(
                        measurementType.trim());
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuantityMeasurementEntity> getErroredMeasurements() {
        return measurementRepository
                .findByIsErrorTrueOrderByCreatedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public long getTotalCount() {
        return measurementRepository.count();
    }

    @Override
    public void deleteAll() {
        // Delete dependent history records first.
        historyRepository.deleteAllInBatch();

        // Then delete the actual measurements.
        measurementRepository.deleteAllInBatch();
    }

    @Override
    public String getPoolStatistics() {
        return "Spring Data JPA repository (managed by HikariCP DataSource).";
    }
}