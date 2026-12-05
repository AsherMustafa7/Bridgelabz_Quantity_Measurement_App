package com.asher.quantitymeasurement.controller;

import com.asher.quantitymeasurement.dto.QuantityDTO;
import com.asher.quantitymeasurement.dto.request.ArithmeticRequestDTO;
import com.asher.quantitymeasurement.dto.request.ComparisonRequestDTO;
import com.asher.quantitymeasurement.dto.request.ConversionRequestDTO;
import com.asher.quantitymeasurement.dto.request.QuantityRequestDTO;
import com.asher.quantitymeasurement.dto.response.ApiResponseDTO;
import com.asher.quantitymeasurement.dto.response.MeasurementHistoryResponseDTO;
import com.asher.quantitymeasurement.dto.response.QuantityResponseDTO;
import com.asher.quantitymeasurement.entity.QuantityMeasurementEntity;
import com.asher.quantitymeasurement.repository.IQuantityMeasurementRepository;
import com.asher.quantitymeasurement.service.IQuantityMeasurementService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/quantities")
public class QuantityMeasurementRestController {

    private final IQuantityMeasurementService quantityService;
    private final IQuantityMeasurementRepository repository;

    public QuantityMeasurementRestController(
            IQuantityMeasurementService quantityService,
            IQuantityMeasurementRepository repository) {

        this.quantityService = quantityService;
        this.repository = repository;
    }

    // CONVERSION

    @PostMapping("/convert")
    public ResponseEntity<ApiResponseDTO<QuantityResponseDTO>> convert(
            @Valid @RequestBody ConversionRequestDTO request) {

        QuantityDTO quantity = toQuantityDTO(request.getQuantity());

        QuantityDTO result = quantityService.convert(
                quantity,
                request.getTargetUnit()
        );

        return ResponseEntity.ok(
                ApiResponseDTO.success(
                        "Conversion completed successfully.",
                        QuantityResponseDTO.from(result)
                )
        );
    }

    // COMPARISON

    @PostMapping("/compare")
    public ResponseEntity<ApiResponseDTO<Boolean>> compare(
            @Valid @RequestBody ComparisonRequestDTO request) {

        boolean result = quantityService.compare(
                toQuantityDTO(request.getFirstQuantity()),
                toQuantityDTO(request.getSecondQuantity())
        );

        return ResponseEntity.ok(
                ApiResponseDTO.success(
                        "Comparison completed successfully.",
                        result
                )
        );
    }

    // ADDITION

    @PostMapping("/add")
    public ResponseEntity<ApiResponseDTO<QuantityResponseDTO>> add(
            @Valid @RequestBody ArithmeticRequestDTO request) {

        QuantityDTO first = toQuantityDTO(request.getFirstQuantity());
        QuantityDTO second = toQuantityDTO(request.getSecondQuantity());

        QuantityDTO result;

        if (request.getTargetUnit() == null
                || request.getTargetUnit().isBlank()) {

            result = quantityService.add(first, second);

        } else {
            result = quantityService.add(
                    first,
                    second,
                    request.getTargetUnit()
            );
        }

        return ResponseEntity.ok(
                ApiResponseDTO.success(
                        "Addition completed successfully.",
                        QuantityResponseDTO.from(result)
                )
        );
    }

    // SUBTRACTION

    @PostMapping("/subtract")
    public ResponseEntity<ApiResponseDTO<QuantityResponseDTO>> subtract(
            @Valid @RequestBody ArithmeticRequestDTO request) {

        QuantityDTO first = toQuantityDTO(request.getFirstQuantity());
        QuantityDTO second = toQuantityDTO(request.getSecondQuantity());

        QuantityDTO result;

        if (request.getTargetUnit() == null
                || request.getTargetUnit().isBlank()) {

            result = quantityService.subtract(first, second);

        } else {
            result = quantityService.subtract(
                    first,
                    second,
                    request.getTargetUnit()
            );
        }

        return ResponseEntity.ok(
                ApiResponseDTO.success(
                        "Subtraction completed successfully.",
                        QuantityResponseDTO.from(result)
                )
        );
    }

    // DIVISION

    @PostMapping("/divide")
    public ResponseEntity<ApiResponseDTO<Double>> divide(
            @Valid @RequestBody ComparisonRequestDTO request) {

        double result = quantityService.divide(
                toQuantityDTO(request.getFirstQuantity()),
                toQuantityDTO(request.getSecondQuantity())
        );

        return ResponseEntity.ok(
                ApiResponseDTO.success(
                        "Division completed successfully.",
                        result
                )
        );
    }

    // COMPLETE HISTORY

    @GetMapping("/history")
    public ResponseEntity<ApiResponseDTO<List<MeasurementHistoryResponseDTO>>>
    getAllMeasurements() {

        List<MeasurementHistoryResponseDTO> history =
                repository.getAllMeasurements()
                        .stream()
                        .map(MeasurementHistoryResponseDTO::from)
                        .toList();

        return ResponseEntity.ok(
                ApiResponseDTO.success(
                        "Measurement history retrieved successfully.",
                        history
                )
        );
    }

    // HISTORY BY OPERATION

    @GetMapping("/history/operation/{operation}")
    public ResponseEntity<ApiResponseDTO<List<MeasurementHistoryResponseDTO>>>
    getMeasurementsByOperation(
            @PathVariable String operation) {

        List<MeasurementHistoryResponseDTO> history =
                repository.getMeasurementsByOperation(operation)
                        .stream()
                        .map(MeasurementHistoryResponseDTO::from)
                        .toList();

        return ResponseEntity.ok(
                ApiResponseDTO.success(
                        "Operation history retrieved successfully.",
                        history
                )
        );
    }

    // HISTORY BY MEASUREMENT TYPE

    @GetMapping("/history/type/{measurementType}")
    public ResponseEntity<ApiResponseDTO<List<MeasurementHistoryResponseDTO>>>
    getMeasurementsByType(
            @PathVariable String measurementType) {

        List<MeasurementHistoryResponseDTO> history =
                repository.getMeasurementsByType(measurementType)
                        .stream()
                        .map(MeasurementHistoryResponseDTO::from)
                        .toList();

        return ResponseEntity.ok(
                ApiResponseDTO.success(
                        "Measurement type history retrieved successfully.",
                        history
                )
        );
    }

    // ERRORED HISTORY

    @GetMapping("/history/errored")
    public ResponseEntity<ApiResponseDTO<List<MeasurementHistoryResponseDTO>>>
    getErroredMeasurements() {

        List<MeasurementHistoryResponseDTO> history =
                repository.getErroredMeasurements()
                        .stream()
                        .map(MeasurementHistoryResponseDTO::from)
                        .toList();

        return ResponseEntity.ok(
                ApiResponseDTO.success(
                        "Errored measurement history retrieved successfully.",
                        history
                )
        );
    }

    // TOTAL HISTORY COUNT

    @GetMapping("/history/count")
    public ResponseEntity<ApiResponseDTO<Long>> getTotalCount() {

        return ResponseEntity.ok(
                ApiResponseDTO.success(
                        "Measurement count retrieved successfully.",
                        repository.getTotalCount()
                )
        );
    }

    // REQUEST DTO MAPPING

    private QuantityDTO toQuantityDTO(QuantityRequestDTO request) {

        return new QuantityDTO(
                request.getValue(),
                request.getUnit(),
                request.getMeasurementType()
        );
    }
}   