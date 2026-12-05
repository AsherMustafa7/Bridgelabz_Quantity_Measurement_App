package com.asher.quantitymeasurement.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "quantity_measurement_history",
    indexes = {
        @Index(
            name = "idx_history_measurement",
            columnList = "measurement_id"
        )
    }
)
public class QuantityMeasurementHistoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "measurement_id", nullable = false)
    private Long measurementId;

    @Column(name = "operation", nullable = false, length = 50)
    private String operation;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    protected QuantityMeasurementHistoryEntity() {
    }

    public QuantityMeasurementHistoryEntity(
            Long measurementId,
            String operation) {

        this.measurementId = measurementId;
        this.operation = operation;
    }

    public Long getId() {
        return id;
    }

    public Long getMeasurementId() {
        return measurementId;
    }

    public String getOperation() {
        return operation;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}