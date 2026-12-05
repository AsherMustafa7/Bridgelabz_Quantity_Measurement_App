package com.asher.quantitymeasurement.entity;

import com.asher.quantitymeasurement.IMeasurable;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "quantity_measurement_entity",
    indexes = {
        @Index(name = "idx_measurement_operation", columnList = "operation"),
        @Index(name = "idx_measurement_type", columnList = "this_measurement_type")
    }
)
public class QuantityMeasurementEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "this_value")
    private double thisValue;

    @Column(name = "this_unit", length = 100)
    private String thisUnit;

    @Column(name = "this_measurement_type", length = 100)
    private String thisMeasurementType;

    @Column(name = "that_value")
    private double thatValue;

    @Column(name = "that_unit", length = 100)
    private String thatUnit;

    @Column(name = "that_measurement_type", length = 100)
    private String thatMeasurementType;

    @Column(name = "operation", nullable = false, length = 50)
    private String operation;

    @Column(name = "result_value")
    private double resultValue;

    @Column(name = "result_unit", length = 100)
    private String resultUnit;

    @Column(name = "result_measurement_type", length = 100)
    private String resultMeasurementType;

    @Column(name = "result_string", length = 500)
    private String resultString;

    @Column(name = "is_error", nullable = false)
    private boolean isError;

    @Column(name = "error_message", length = 1000)
    private String errorMessage;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // Required by JPA.
    protected QuantityMeasurementEntity() {
    }

    public QuantityMeasurementEntity(
            QuantityModel<? extends IMeasurable> thisQuantity,
            QuantityModel<? extends IMeasurable> thatQuantity,
            String operation) {

        if (thisQuantity != null) {
            this.thisValue = thisQuantity.getValue();
            this.thisUnit = thisQuantity.getUnit().getUnitName();
            this.thisMeasurementType =
                    IMeasurable.getMeasurementType(this.thisUnit);
        }

        if (thatQuantity != null) {
            this.thatValue = thatQuantity.getValue();
            this.thatUnit = thatQuantity.getUnit().getUnitName();
            this.thatMeasurementType =
                    IMeasurable.getMeasurementType(this.thatUnit);
        }

        this.operation = operation;
    }

    public QuantityMeasurementEntity(
            QuantityModel<? extends IMeasurable> thisQuantity,
            QuantityModel<? extends IMeasurable> thatQuantity,
            String operation,
            String result) {

        this(thisQuantity, thatQuantity, operation);
        this.resultString = result;
    }

    public QuantityMeasurementEntity(
            QuantityModel<? extends IMeasurable> thisQuantity,
            QuantityModel<? extends IMeasurable> thatQuantity,
            String operation,
            QuantityModel<? extends IMeasurable> result) {

        this(thisQuantity, thatQuantity, operation);

        if (result != null) {
            this.resultValue = result.getValue();
            this.resultUnit = result.getUnit().getUnitName();
            this.resultMeasurementType =
                    IMeasurable.getMeasurementType(this.resultUnit);
        }
    }

    public QuantityMeasurementEntity(
            QuantityModel<? extends IMeasurable> thisQuantity,
            QuantityModel<? extends IMeasurable> thatQuantity,
            String operation,
            String errorMessage,
            boolean isError) {

        this(thisQuantity, thatQuantity, operation);
        this.errorMessage = errorMessage;
        this.isError = isError;
    }

    // Retained for the existing JDBC repository.
    public QuantityMeasurementEntity(
            double thisValue,
            String thisUnit,
            String thisMeasurementType,
            double thatValue,
            String thatUnit,
            String thatMeasurementType,
            String operation,
            double resultValue,
            String resultUnit,
            String resultMeasurementType,
            String resultString,
            boolean isError,
            String errorMessage) {

        this.thisValue = thisValue;
        this.thisUnit = thisUnit;
        this.thisMeasurementType = thisMeasurementType;
        this.thatValue = thatValue;
        this.thatUnit = thatUnit;
        this.thatMeasurementType = thatMeasurementType;
        this.operation = operation;
        this.resultValue = resultValue;
        this.resultUnit = resultUnit;
        this.resultMeasurementType = resultMeasurementType;
        this.resultString = resultString;
        this.isError = isError;
        this.errorMessage = errorMessage;
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public double getThisValue() {
        return thisValue;
    }

    public String getThisUnit() {
        return thisUnit;
    }

    public String getThisMeasurementType() {
        return thisMeasurementType;
    }

    public double getThatValue() {
        return thatValue;
    }

    public String getThatUnit() {
        return thatUnit;
    }

    public String getThatMeasurementType() {
        return thatMeasurementType;
    }

    public String getOperation() {
        return operation;
    }

    public double getResultValue() {
        return resultValue;
    }

    public String getResultUnit() {
        return resultUnit;
    }

    public String getResultMeasurementType() {
        return resultMeasurementType;
    }

    public String getResultString() {
        return resultString;
    }

    public boolean isError() {
        return isError;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}