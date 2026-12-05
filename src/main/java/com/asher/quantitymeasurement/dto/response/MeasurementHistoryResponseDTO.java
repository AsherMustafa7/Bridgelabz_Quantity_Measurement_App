package com.asher.quantitymeasurement.dto.response;

import com.asher.quantitymeasurement.entity.QuantityMeasurementEntity;

import java.time.LocalDateTime;

public class MeasurementHistoryResponseDTO {

    private Long id;
    private String operation;

    private double thisValue;
    private String thisUnit;
    private String thisMeasurementType;

    private double thatValue;
    private String thatUnit;
    private String thatMeasurementType;

    private double resultValue;
    private String resultUnit;
    private String resultMeasurementType;

    private String resultString;
    private boolean error;
    private String errorMessage;
    private LocalDateTime createdAt;

    public MeasurementHistoryResponseDTO() {
    }

    public static MeasurementHistoryResponseDTO from(
            QuantityMeasurementEntity entity) {

        MeasurementHistoryResponseDTO dto =
                new MeasurementHistoryResponseDTO();

        dto.id = entity.getId();
        dto.operation = entity.getOperation();

        dto.thisValue = entity.getThisValue();
        dto.thisUnit = entity.getThisUnit();
        dto.thisMeasurementType = entity.getThisMeasurementType();

        dto.thatValue = entity.getThatValue();
        dto.thatUnit = entity.getThatUnit();
        dto.thatMeasurementType = entity.getThatMeasurementType();

        dto.resultValue = entity.getResultValue();
        dto.resultUnit = entity.getResultUnit();
        dto.resultMeasurementType = entity.getResultMeasurementType();

        dto.resultString = entity.getResultString();
        dto.error = entity.isError();
        dto.errorMessage = entity.getErrorMessage();
        dto.createdAt = entity.getCreatedAt();

        return dto;
    }

    public Long getId() {
        return id;
    }

    public String getOperation() {
        return operation;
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
        return error;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}