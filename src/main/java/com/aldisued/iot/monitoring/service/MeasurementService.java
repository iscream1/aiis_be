package com.aldisued.iot.monitoring.service;

import com.aldisued.iot.monitoring.entity.SensorReading;
import com.aldisued.iot.monitoring.entity.SensorType;
import com.aldisued.iot.monitoring.repository.SensorReadingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class MeasurementService {

  private final SensorReadingRepository sensorReadingRepository;

  public MeasurementService(SensorReadingRepository sensorReadingRepository) {
    this.sensorReadingRepository = sensorReadingRepository;
  }

  @Transactional(readOnly = true)
  public List<Double> getMeasurementValuesBySensorType(SensorType sensorType, LocalDateTime from,
      LocalDateTime to) {
    return sensorReadingRepository.findAllBySensor_TypeAndTimestampBetweenOrderByTimestamp(sensorType, from, to).stream().map(SensorReading::getValue).toList();
  }

  @Transactional(readOnly = true)
  public Optional<Double> getAverageTemperature(LocalDateTime from, LocalDateTime to) {
    List<SensorReading> allByTimestampBetween = sensorReadingRepository.findAllBySensor_TypeAndTimestampBetween(SensorType.TEMPERATURE, from, to);
    if (allByTimestampBetween.isEmpty()) {
      return Optional.empty();
    }
    double sum = allByTimestampBetween.stream().mapToDouble(SensorReading::getValue).sum();
    return Optional.of(sum / allByTimestampBetween.size());
  }

}
