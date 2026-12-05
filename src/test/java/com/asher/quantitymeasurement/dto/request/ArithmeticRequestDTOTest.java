package com.asher.quantitymeasurement.dto.request;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ArithmeticRequestDTOTest {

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
    void shouldAcceptValidArithmeticRequestWithoutTargetUnit() {
        ArithmeticRequestDTO request = new ArithmeticRequestDTO(
                new QuantityRequestDTO(2.0, "FEET", "LENGTH"),
                new QuantityRequestDTO(12.0, "INCHES", "LENGTH"),
                null
        );

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void shouldAcceptValidArithmeticRequestWithTargetUnit() {
        ArithmeticRequestDTO request = new ArithmeticRequestDTO(
                new QuantityRequestDTO(2.0, "FEET", "LENGTH"),
                new QuantityRequestDTO(12.0, "INCHES", "LENGTH"),
                "YARDS"
        );

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectMissingFirstQuantity() {
        ArithmeticRequestDTO request = new ArithmeticRequestDTO(
                null,
                new QuantityRequestDTO(12.0, "INCHES", "LENGTH"),
                "FEET"
        );

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectInvalidNestedSecondQuantity() {
        ArithmeticRequestDTO request = new ArithmeticRequestDTO(
                new QuantityRequestDTO(2.0, "FEET", "LENGTH"),
                new QuantityRequestDTO(12.0, " ", "LENGTH"),
                "FEET"
        );

        assertFalse(validator.validate(request).isEmpty());
    }
}
