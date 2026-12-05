package com.asher.quantitymeasurement.integration;

import com.asher.quantitymeasurement.dto.QuantityDTO;
import com.asher.quantitymeasurement.entity.QuantityMeasurementEntity;
import com.asher.quantitymeasurement.entity.QuantityMeasurementHistoryEntity;
import com.asher.quantitymeasurement.exception.QuantityMeasurementException;
import com.asher.quantitymeasurement.repository.IQuantityMeasurementRepository;
import com.asher.quantitymeasurement.repository.QuantityMeasurementHistoryJpaRepository;
import com.asher.quantitymeasurement.repository.QuantityMeasurementJpaRepository;
import com.asher.quantitymeasurement.service.IQuantityMeasurementService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.reset;

@SpringBootTest
class QuantityMeasurementJpaPersistenceIntegrationTest {

    @Autowired
    private IQuantityMeasurementService service;

    @Autowired
    private IQuantityMeasurementRepository repository;

    @Autowired
    private QuantityMeasurementJpaRepository measurementJpaRepository;

    @MockitoSpyBean
    private QuantityMeasurementHistoryJpaRepository historyJpaRepository;

    @BeforeEach
    void setUp() {
        reset(historyJpaRepository);
        repository.deleteAll();
    }

    @Test
    void shouldPersistAllFourMeasurementTypesWithMatchingHistory() {
        service.convert(new QuantityDTO(10.0, "FEET", "LENGTH"), "INCHES");
        service.convert(new QuantityDTO(5.0, "KILOGRAM", "WEIGHT"), "GRAM");
        service.convert(new QuantityDTO(2.0, "LITRE", "VOLUME"), "MILLILITRE");
        service.convert(new QuantityDTO(100.0, "CELSIUS", "TEMPERATURE"), "FAHRENHEIT");

        assertEquals(4, repository.getTotalCount());
        assertEquals(4, historyJpaRepository.count());

        assertEquals(1, repository.getMeasurementsByType("LENGTH").size());
        assertEquals(1, repository.getMeasurementsByType("WEIGHT").size());
        assertEquals(1, repository.getMeasurementsByType("VOLUME").size());
        assertEquals(1, repository.getMeasurementsByType("TEMPERATURE").size());

        List<QuantityMeasurementEntity> measurements =
                measurementJpaRepository.findAll();
        List<QuantityMeasurementHistoryEntity> histories =
                historyJpaRepository.findAll();

        for (QuantityMeasurementHistoryEntity history : histories) {
            assertNotNull(history.getId());
            assertNotNull(history.getCreatedAt());
            assertEquals("CONVERT", history.getOperation());
            assertTrue(
                    measurements.stream()
                            .anyMatch(m -> m.getId().equals(history.getMeasurementId()))
            );
        }
    }

    @Test
    void shouldCommitFailedOperationsAndHistoryEvenWhenServiceThrows() {
        assertThrows(
                QuantityMeasurementException.class,
                () -> service.add(
                        new QuantityDTO(25.0, "CELSIUS", "TEMPERATURE"),
                        new QuantityDTO(10.0, "CELSIUS", "TEMPERATURE")
                )
        );

        assertThrows(
                QuantityMeasurementException.class,
                () -> service.divide(
                        new QuantityDTO(10.0, "FEET", "LENGTH"),
                        new QuantityDTO(0.0, "FEET", "LENGTH")
                )
        );

        assertThrows(
                QuantityMeasurementException.class,
                () -> service.convert(
                        new QuantityDTO(1.0, "FEET", "LENGTH"),
                        "KILOGRAM"
                )
        );

        assertEquals(3, repository.getTotalCount());
        assertEquals(3, historyJpaRepository.count());
        assertEquals(3, repository.getErroredMeasurements().size());
        assertTrue(
                repository.getErroredMeasurements()
                        .stream()
                        .allMatch(e -> e.isError() && e.getErrorMessage() != null)
        );
    }

    @Test
    void shouldRollbackMeasurementWhenHistoryInsertFails() {
        doThrow(new RuntimeException("Simulated history persistence failure"))
                .when(historyJpaRepository)
                .save(any(QuantityMeasurementHistoryEntity.class));

        assertThrows(
                QuantityMeasurementException.class,
                () -> service.convert(
                        new QuantityDTO(1.0, "FEET", "LENGTH"),
                        "INCHES"
                )
        );

        // Transaction rollback must prevent orphan rows in quantity_measurement_entity.
        assertEquals(0, measurementJpaRepository.count());
        assertEquals(0, historyJpaRepository.count());
    }

    @Test
    void shouldDeleteHistoryBeforeMeasurementsCleanly() {
        service.add(
                new QuantityDTO(2.0, "FEET", "LENGTH"),
                new QuantityDTO(12.0, "INCHES", "LENGTH")
        );
        service.subtract(
                new QuantityDTO(5.0, "KILOGRAM", "WEIGHT"),
                new QuantityDTO(1000.0, "GRAM", "WEIGHT")
        );

        assertEquals(2, measurementJpaRepository.count());
        assertEquals(2, historyJpaRepository.count());

        repository.deleteAll();

        assertEquals(0, measurementJpaRepository.count());
        assertEquals(0, historyJpaRepository.count());
    }
}
