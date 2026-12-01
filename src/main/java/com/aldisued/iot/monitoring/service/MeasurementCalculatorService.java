package com.aldisued.iot.monitoring.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
public class MeasurementCalculatorService {

  @Transactional(readOnly = true)
  public List<Double> filterByAverageDeviation(List<Double> values, Double deviation) {
    if (deviation == null || !Double.isFinite(deviation) || deviation < 0.0 || deviation > 1.0) {
      throw new IllegalArgumentException("Invalid deviation: " + deviation);
    }
    if (values == null || values.isEmpty()) {
      return Collections.emptyList();
    }
    if (values.stream().anyMatch(v -> v == null || !Double.isFinite(v))) {
      throw new IllegalArgumentException("Values must not contain null, NaN, or infinite numbers");
    }

    double average = values.stream().mapToDouble(Double::doubleValue).average().orElseThrow();
    double maxDiff = Math.abs(average) * deviation;

    return values.stream()
        .filter(v -> Math.abs(v - average) <= maxDiff)
        .toList();
  }

}
