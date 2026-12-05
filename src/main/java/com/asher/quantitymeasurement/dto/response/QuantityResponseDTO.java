package com.asher.quantitymeasurement.dto.response;

import com.asher.quantitymeasurement.dto.QuantityDTO;

public class QuantityResponseDTO {

    private double value;
    private String unit;
    private String measurementType;

    public QuantityResponseDTO() {
    }

    public QuantityResponseDTO(double value, String unit, String measurementType) {
        this.value = value;
        this.unit = unit;
        this.measurementType = measurementType;
    }

    public static QuantityResponseDTO from(QuantityDTO quantityDTO) {
        return new QuantityResponseDTO(
                quantityDTO.getValue(),
                quantityDTO.getUnit(),
                quantityDTO.getMeasurementType()
        );
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        this.value = value;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getMeasurementType() {
        return measurementType;
    }

    public void setMeasurementType(String measurementType) {
        this.measurementType = measurementType;
    }
}