package com.asher.quantitymeasurement.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ConversionRequestDTO {

    @Valid
    @NotNull(message = "Quantity is required")
    private QuantityRequestDTO quantity;

    @NotBlank(message = "Target unit is required")
    private String targetUnit;

    public ConversionRequestDTO() {
    }

    public ConversionRequestDTO(QuantityRequestDTO quantity, String targetUnit) {
        this.quantity = quantity;
        this.targetUnit = targetUnit;
    }

    public QuantityRequestDTO getQuantity() {
        return quantity;
    }

    public void setQuantity(QuantityRequestDTO quantity) {
        this.quantity = quantity;
    }

    public String getTargetUnit() {
        return targetUnit;
    }

    public void setTargetUnit(String targetUnit) {
        this.targetUnit = targetUnit;
    }
}