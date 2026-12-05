package com.asher.quantitymeasurement.controller;

import com.asher.quantitymeasurement.repository.IQuantityMeasurementRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class QuantityMeasurementRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private IQuantityMeasurementRepository repository;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    @Test
    void shouldConvertQuantity() throws Exception {

        String request = """
                {
                    "quantity": {
                        "value": 1.0,
                        "unit": "FEET",
                        "measurementType": "LENGTH"
                    },
                    "targetUnit": "INCHES"
                }
                """;

        mockMvc.perform(post("/api/v1/quantities/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.value").value(12.0))
                .andExpect(jsonPath("$.data.unit").value("INCHES"))
                .andExpect(jsonPath("$.data.measurementType")
                        .value("LENGTH"));
    }

    @Test
    void shouldAddQuantities() throws Exception {

        String request = """
                {
                    "firstQuantity": {
                        "value": 2.0,
                        "unit": "FEET",
                        "measurementType": "LENGTH"
                    },
                    "secondQuantity": {
                        "value": 3.0,
                        "unit": "FEET",
                        "measurementType": "LENGTH"
                    }
                }
                """;

        mockMvc.perform(post("/api/v1/quantities/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.value").value(5.0))
                .andExpect(jsonPath("$.data.unit").value("FEET"));
    }

    @Test
    void shouldCompareQuantities() throws Exception {

        String request = """
                {
                    "firstQuantity": {
                        "value": 1.0,
                        "unit": "FEET",
                        "measurementType": "LENGTH"
                    },
                    "secondQuantity": {
                        "value": 12.0,
                        "unit": "INCHES",
                        "measurementType": "LENGTH"
                    }
                }
                """;

        mockMvc.perform(post("/api/v1/quantities/compare")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value(true));
    }

    @Test
    void shouldRejectInvalidRequest() throws Exception {

        String request = """
                {
                    "quantity": {
                        "value": 1.0,
                        "unit": "",
                        "measurementType": "LENGTH"
                    },
                    "targetUnit": "INCHES"
                }
                """;

        mockMvc.perform(post("/api/v1/quantities/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error")
                        .value("Validation Failed"));
    }

    @Test
    void shouldRetrieveMeasurementHistory() throws Exception {

        String request = """
                {
                    "quantity": {
                        "value": 1.0,
                        "unit": "FEET",
                        "measurementType": "LENGTH"
                    },
                    "targetUnit": "INCHES"
                }
                """;

        mockMvc.perform(post("/api/v1/quantities/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/quantities/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].operation")
                        .value("CONVERT"));
    }

    @Test
    void shouldRetrieveTotalMeasurementCount() throws Exception {

        mockMvc.perform(get("/api/v1/quantities/history/count"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value(0));
    }

    @Test
    void shouldPersistFailedOperationInHistory() throws Exception {

        String request = """
                {
                    "quantity": {
                        "value": 1.0,
                        "unit": "FEET",
                        "measurementType": "LENGTH"
                    },
                    "targetUnit": "KILOGRAM"
                }
                """;

        mockMvc.perform(post("/api/v1/quantities/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message",
                        containsString("CONVERT operation failed")));

        // The failed operation must still be recorded.
        org.junit.jupiter.api.Assertions.assertEquals(
                1,
                repository.getTotalCount()
        );
    }

    @Test
    void shouldConvertWeightVolumeAndTemperature() throws Exception {

        String weightRequest = """
                {
                    "quantity": {
                        "value": 5.0,
                        "unit": "KILOGRAM",
                        "measurementType": "WEIGHT"
                    },
                    "targetUnit": "GRAM"
                }
                """;

        mockMvc.perform(post("/api/v1/quantities/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(weightRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.value").value(5000.0))
                .andExpect(jsonPath("$.data.unit").value("GRAM"));

        String volumeRequest = """
                {
                    "quantity": {
                        "value": 2.0,
                        "unit": "LITRE",
                        "measurementType": "VOLUME"
                    },
                    "targetUnit": "MILLILITRE"
                }
                """;

        mockMvc.perform(post("/api/v1/quantities/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(volumeRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.value").value(2000.0))
                .andExpect(jsonPath("$.data.unit").value("MILLILITRE"));

        String temperatureRequest = """
                {
                    "quantity": {
                        "value": 100.0,
                        "unit": "CELSIUS",
                        "measurementType": "TEMPERATURE"
                    },
                    "targetUnit": "FAHRENHEIT"
                }
                """;

        mockMvc.perform(post("/api/v1/quantities/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(temperatureRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.value").value(212.0))
                .andExpect(jsonPath("$.data.unit").value("FAHRENHEIT"));
    }

    @Test
    void shouldAddQuantitiesWithTargetUnit() throws Exception {

        String request = """
                {
                    "firstQuantity": {
                        "value": 1.0,
                        "unit": "FEET",
                        "measurementType": "LENGTH"
                    },
                    "secondQuantity": {
                        "value": 12.0,
                        "unit": "INCHES",
                        "measurementType": "LENGTH"
                    },
                    "targetUnit": "INCHES"
                }
                """;

        mockMvc.perform(post("/api/v1/quantities/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.value").value(24.0))
                .andExpect(jsonPath("$.data.unit").value("INCHES"));
    }

    @Test
    void shouldSubtractQuantitiesWithAndWithoutTargetUnit() throws Exception {

        String defaultUnitRequest = """
                {
                    "firstQuantity": {
                        "value": 3.0,
                        "unit": "FEET",
                        "measurementType": "LENGTH"
                    },
                    "secondQuantity": {
                        "value": 12.0,
                        "unit": "INCHES",
                        "measurementType": "LENGTH"
                    }
                }
                """;

        mockMvc.perform(post("/api/v1/quantities/subtract")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(defaultUnitRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.value").value(2.0))
                .andExpect(jsonPath("$.data.unit").value("FEET"));

        String targetUnitRequest = """
                {
                    "firstQuantity": {
                        "value": 3.0,
                        "unit": "FEET",
                        "measurementType": "LENGTH"
                    },
                    "secondQuantity": {
                        "value": 12.0,
                        "unit": "INCHES",
                        "measurementType": "LENGTH"
                    },
                    "targetUnit": "INCHES"
                }
                """;

        mockMvc.perform(post("/api/v1/quantities/subtract")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(targetUnitRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.value").value(24.0))
                .andExpect(jsonPath("$.data.unit").value("INCHES"));
    }

    @Test
    void shouldDivideQuantitiesAndRejectZeroDivisor() throws Exception {

        String validRequest = """
                {
                    "firstQuantity": {
                        "value": 24.0,
                        "unit": "INCHES",
                        "measurementType": "LENGTH"
                    },
                    "secondQuantity": {
                        "value": 1.0,
                        "unit": "FEET",
                        "measurementType": "LENGTH"
                    }
                }
                """;

        mockMvc.perform(post("/api/v1/quantities/divide")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value(2.0));

        String zeroDivisorRequest = """
                {
                    "firstQuantity": {
                        "value": 10.0,
                        "unit": "FEET",
                        "measurementType": "LENGTH"
                    },
                    "secondQuantity": {
                        "value": 0.0,
                        "unit": "FEET",
                        "measurementType": "LENGTH"
                    }
                }
                """;

        mockMvc.perform(post("/api/v1/quantities/divide")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(zeroDivisorRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error")
                        .value("Quantity Measurement Error"));
    }

    @Test
    void shouldRejectTemperatureArithmeticAndMalformedJson() throws Exception {

        String temperatureAddRequest = """
                {
                    "firstQuantity": {
                        "value": 25.0,
                        "unit": "CELSIUS",
                        "measurementType": "TEMPERATURE"
                    },
                    "secondQuantity": {
                        "value": 10.0,
                        "unit": "CELSIUS",
                        "measurementType": "TEMPERATURE"
                    }
                }
                """;

        mockMvc.perform(post("/api/v1/quantities/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(temperatureAddRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error")
                        .value("Quantity Measurement Error"));

        mockMvc.perform(post("/api/v1/quantities/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"quantity\": { \"value\": \"not-a-number\" } }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Invalid Request"));
    }

    @Test
    void shouldFilterHistoryByOperationTypeAndErrored() throws Exception {

        String lengthConvert = """
                {
                    "quantity": {
                        "value": 10.0,
                        "unit": "FEET",
                        "measurementType": "LENGTH"
                    },
                    "targetUnit": "INCHES"
                }
                """;

        String weightAdd = """
                {
                    "firstQuantity": {
                        "value": 2.0,
                        "unit": "KILOGRAM",
                        "measurementType": "WEIGHT"
                    },
                    "secondQuantity": {
                        "value": 1000.0,
                        "unit": "GRAM",
                        "measurementType": "WEIGHT"
                    }
                }
                """;

        String invalidConvert = """
                {
                    "quantity": {
                        "value": 1.0,
                        "unit": "FEET",
                        "measurementType": "LENGTH"
                    },
                    "targetUnit": "LITRE"
                }
                """;

        mockMvc.perform(post("/api/v1/quantities/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(lengthConvert))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/quantities/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(weightAdd))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/quantities/convert")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidConvert))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/v1/quantities/history/operation/add"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].operation").value("ADD"));

        mockMvc.perform(get("/api/v1/quantities/history/type/weight"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].thisMeasurementType")
                        .value("WEIGHT"));

        mockMvc.perform(get("/api/v1/quantities/history/errored"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].error").value(true));

        mockMvc.perform(get("/api/v1/quantities/history/count"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value(3));
    }

    @Test
    void shouldExposeActuatorAndOpenApiEndpoints() throws Exception {

        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(get("/actuator/info"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/quantities/convert']").exists());
    }
}