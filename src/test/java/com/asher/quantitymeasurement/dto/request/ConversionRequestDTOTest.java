package com.asher.quantitymeasurement.dto.request;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConversionRequestDTOTest {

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
    void shouldAcceptValidConversionRequest() {
        QuantityRequestDTO quantity =
                new QuantityRequestDTO(10.0, "FEET", "LENGTH");

        ConversionRequestDTO request =
                new ConversionRequestDTO(quantity, "INCHES");

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectMissingQuantity() {
        ConversionRequestDTO request =
                new ConversionRequestDTO(null, "INCHES");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectBlankTargetUnit() {
        QuantityRequestDTO quantity =
                new QuantityRequestDTO(10.0, "FEET", "LENGTH");

        ConversionRequestDTO request =
                new ConversionRequestDTO(quantity, " ");

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldValidateNestedQuantity() {
        QuantityRequestDTO quantity =
                new QuantityRequestDTO(null, "FEET", "LENGTH");

        ConversionRequestDTO request =
                new ConversionRequestDTO(quantity, "INCHES");

        assertFalse(validator.validate(request).isEmpty());
    }
}