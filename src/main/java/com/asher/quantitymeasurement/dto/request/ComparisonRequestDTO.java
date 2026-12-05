package com.asher.quantitymeasurement.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public class ComparisonRequestDTO {

    @Valid
    @NotNull(message = "First quantity is required")
    private QuantityRequestDTO firstQuantity;

    @Valid
    @NotNull(message = "Second quantity is required")
    private QuantityRequestDTO secondQuantity;

    public ComparisonRequestDTO() {
    }

    public ComparisonRequestDTO(
            QuantityRequestDTO firstQuantity,
            QuantityRequestDTO secondQuantity) {
        this.firstQuantity = firstQuantity;
        this.secondQuantity = secondQuantity;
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
}