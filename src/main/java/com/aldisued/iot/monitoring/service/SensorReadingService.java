package com.aldisued.iot.monitoring.service;

import com.aldisued.iot.monitoring.dto.SensorReadingDto;
import com.aldisued.iot.monitoring.entity.Alert;
import com.aldisued.iot.monitoring.entity.Sensor;
import com.aldisued.iot.monitoring.entity.SensorReading;
import com.aldisued.iot.monitoring.mapper.SensorReadingMapper;
import com.aldisued.iot.monitoring.repository.AlertRepository;
import com.aldisued.iot.monitoring.repository.SensorReadingRepository;
import com.aldisued.iot.monitoring.repository.SensorRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SensorReadingService {

  private final SensorReadingRepository sensorReadingRepository;
  private final SensorRepository sensorRepository;
  private final SensorReadingMapper sensorReadingMapper;
  private final AlertRepository alertRepository;

  public SensorReadingService(SensorReadingRepository sensorReadingRepository,
                              SensorRepository sensorRepository,
                              SensorReadingMapper sensorReadingMapper, AlertRepository alertRepository) {
    this.sensorReadingRepository = sensorReadingRepository;
    this.sensorRepository = sensorRepository;
    this.sensorReadingMapper = sensorReadingMapper;
    this.alertRepository = alertRepository;
  }

  @Transactional
  public SensorReading saveSensorReading(SensorReadingDto sensorReadingDto) {
    Sensor sensor = sensorRepository.findById(sensorReadingDto.sensorId())
        .orElseThrow(() -> new EntityNotFoundException(
            "Sensor not found: " + sensorReadingDto.sensorId()));
    SensorReading sensorReading = sensorReadingMapper.toEntity(sensorReadingDto, sensor);
    SensorReading saved = sensorReadingRepository.save(sensorReading);
    alertReading(sensorReadingDto, sensor);
    return saved;
  }

  private void alertReading(SensorReadingDto sensorReadingDto, Sensor sensor) {
      switch (sensor.getType()) {
        case TEMPERATURE -> {
          if (sensorReadingDto.value() > 40.0 || sensorReadingDto.value() < -20.0) {
            alertRepository.save(new Alert("Temperature out of range: " + sensorReadingDto.value(), sensorReadingDto.timestamp(), sensor));
          }
        }
        case HUMIDITY -> {
          if (sensorReadingDto.value() > 90.0) {
            alertRepository.save(new Alert("Humidity too high: " + sensorReadingDto.value(), sensorReadingDto.timestamp(), sensor));
          }
        }
        case ATMOSPHERIC_PRESSURE -> {
          if (sensorReadingDto.value() < 950.0 || sensorReadingDto.value() > 1050.0) {
            alertRepository.save(new Alert("Pressure out of range: " + sensorReadingDto.value(), sensorReadingDto.timestamp(), sensor));
          }
        }
      }
  }

}
