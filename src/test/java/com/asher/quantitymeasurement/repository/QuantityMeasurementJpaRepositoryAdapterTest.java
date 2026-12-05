package com.asher.quantitymeasurement.repository;

import com.asher.quantitymeasurement.entity.QuantityMeasurementEntity;
import com.asher.quantitymeasurement.entity.QuantityMeasurementHistoryEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import(QuantityMeasurementJpaRepositoryAdapter.class)
class QuantityMeasurementJpaRepositoryAdapterTest {

    @Autowired
    private QuantityMeasurementJpaRepositoryAdapter adapter;

    @Autowired
    private QuantityMeasurementJpaRepository measurementRepository;

    @Autowired
    private QuantityMeasurementHistoryJpaRepository historyRepository;

    @BeforeEach
    void setUp() {
        historyRepository.deleteAll();
        measurementRepository.deleteAll();
    }

    @Test
    void shouldSaveMeasurementAndHistory() {

        QuantityMeasurementEntity entity = createEntity("CONVERT");

        adapter.save(entity);

        assertEquals(1, adapter.getTotalCount());
        assertEquals(1, historyRepository.count());

        QuantityMeasurementEntity saved =
                adapter.getAllMeasurements().get(0);

        assertNotNull(saved.getId());
        assertNotNull(saved.getCreatedAt());
        assertEquals("CONVERT", saved.getOperation());

        QuantityMeasurementHistoryEntity history =
                historyRepository.findAll().get(0);

        assertEquals(saved.getId(), history.getMeasurementId());
        assertEquals("CONVERT", history.getOperation());
    }

    @Test
    void shouldRetrieveMeasurementsByOperation() {

        adapter.save(createEntity("ADD"));
        adapter.save(createEntity("CONVERT"));

        List<QuantityMeasurementEntity> results =
                adapter.getMeasurementsByOperation("ADD");

        assertEquals(1, results.size());
        assertEquals("ADD", results.get(0).getOperation());
    }

    @Test
    void shouldRetrieveMeasurementsByType() {

        QuantityMeasurementEntity entity =
                new QuantityMeasurementEntity(
                        10, "FEET", "LENGTH",
                        5, "INCHES", "LENGTH",
                        "ADD",
                        10.4167, "FEET", "LENGTH",
                        null, false, null
                );

        adapter.save(entity);

        List<QuantityMeasurementEntity> results =
                adapter.getMeasurementsByType("LENGTH");

        assertEquals(1, results.size());
        assertEquals("LENGTH",
                results.get(0).getThisMeasurementType());
    }

    @Test
    void shouldDeleteMeasurementsAndHistory() {

        adapter.save(createEntity("ADD"));
        adapter.save(createEntity("CONVERT"));

        adapter.deleteAll();

        assertEquals(0, measurementRepository.count());
        assertEquals(0, historyRepository.count());
    }

    @Test
    void shouldRejectNullMeasurement() {

        assertThrows(
                IllegalArgumentException.class,
                () -> adapter.save(null)
        );
    }

    @Test
    void shouldRetrieveErroredMeasurementsOnly() {

        adapter.save(createEntity("ADD"));

        QuantityMeasurementEntity errorEntity =
                new QuantityMeasurementEntity(
                        10, "CELSIUS", "TEMPERATURE",
                        20, "CELSIUS", "TEMPERATURE",
                        "ADD",
                        0, null, null,
                        null, true, "ADD operation failed: unsupported"
                );

        adapter.save(errorEntity);

        List<QuantityMeasurementEntity> errored =
                adapter.getErroredMeasurements();

        assertEquals(1, errored.size());
        assertTrue(errored.get(0).isError());
        assertEquals("ADD", errored.get(0).getOperation());
    }

    @Test
    void shouldFilterOperationAndTypeCaseInsensitively() {

        adapter.save(createEntity("CONVERT"));

        assertEquals(
                1,
                adapter.getMeasurementsByOperation("convert").size()
        );
        assertEquals(
                1,
                adapter.getMeasurementsByType("length").size()
        );
    }

    @Test
    void shouldRejectBlankOperationOrTypeFilters() {

        assertThrows(
                IllegalArgumentException.class,
                () -> adapter.getMeasurementsByOperation(" ")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> adapter.getMeasurementsByType(" ")
        );
    }

    private QuantityMeasurementEntity createEntity(String operation) {

        return new QuantityMeasurementEntity(
                10, "FEET", "LENGTH",
                5, "INCHES", "LENGTH",
                operation,
                10, "FEET", "LENGTH",
                null, false, null
        );
    }
}