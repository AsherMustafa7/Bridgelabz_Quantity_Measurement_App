package com.asher.quantitymeasurement.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public class ArithmeticRequestDTO {

    @Valid
    @NotNull(message = "First quantity is required")
    private QuantityRequestDTO firstQuantity;

    @Valid
    @NotNull(message = "Second quantity is required")
    private QuantityRequestDTO secondQuantity;

    private String targetUnit;

    public ArithmeticRequestDTO() {
    }

    public ArithmeticRequestDTO(
            QuantityRequestDTO firstQuantity,
            QuantityRequestDTO secondQuantity,
            String targetUnit) {
        this.firstQuantity = firstQuantity;
        this.secondQuantity = secondQuantity;
        this.targetUnit = targetUnit;
    }

    public QuantityRequestDTO getFirstQuantity() {
        return firstQuantity;
    }

    public void setFirstQuantity(QuantityRequestDTO firstQuantity) {
        this.firstQuantity = firstQuantity;
    }

    public QuantityRequestDTO getSecondQuantity() {
        return secondQuantity;
    }

    public void setSecondQuantity(QuantityRequestDTO secondQuantity) {
        this.secondQuantity = secondQuantity;
    }

    public String getTargetUnit() {
        return targetUnit;
    }

    public void setTargetUnit(String targetUnit) {
        this.targetUnit = targetUnit;
    }
}