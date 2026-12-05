package com.asher.quantitymeasurement.dto.request;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class QuantityRequestDTOTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    @Test
    void shouldAcceptValidQuantity() {
        QuantityRequestDTO request =
                new QuantityRequestDTO(10.0, "FEET", "LENGTH");

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectNullValue() {
        QuantityRequestDTO request =
                new QuantityRequestDTO(null, "FEET", "LENGTH");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectBlankUnit() {
        QuantityRequestDTO request =
                new QuantityRequestDTO(10.0, " ", "LENGTH");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectBlankMeasurementType() {
        QuantityRequestDTO request =
                new QuantityRequestDTO(10.0, "FEET", "");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldAllowNegativeTemperatureValue() {
        QuantityRequestDTO request =
                new QuantityRequestDTO(-10.0, "CELSIUS", "TEMPERATURE");

        assertTrue(validator.validate(request).isEmpty());
    }
}