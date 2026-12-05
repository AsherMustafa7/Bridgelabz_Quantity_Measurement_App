package com.asher.quantitymeasurement.dto.request;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ComparisonRequestDTOTest {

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
    void shouldAcceptValidComparisonRequest() {
        ComparisonRequestDTO request = new ComparisonRequestDTO(
                new QuantityRequestDTO(1.0, "FEET", "LENGTH"),
                new QuantityRequestDTO(12.0, "INCHES", "LENGTH")
        );

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectMissingSecondQuantity() {
        ComparisonRequestDTO request = new ComparisonRequestDTO(
                new QuantityRequestDTO(1.0, "FEET", "LENGTH"),
                null
        );

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void shouldRejectInvalidNestedFirstQuantity() {
        ComparisonRequestDTO request = new ComparisonRequestDTO(
                new QuantityRequestDTO(null, "FEET", "LENGTH"),
                new QuantityRequestDTO(12.0, "INCHES", "LENGTH")
        );

        assertFalse(validator.validate(request).isEmpty());
    }
}
