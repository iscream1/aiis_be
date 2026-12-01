package com.aldisued.iot.monitoring.service;

import com.aldisued.iot.monitoring.dto.AlertDto;
import com.aldisued.iot.monitoring.entity.Alert;
import com.aldisued.iot.monitoring.entity.Sensor;
import com.aldisued.iot.monitoring.mapper.AlertMapper;
import com.aldisued.iot.monitoring.repository.AlertRepository;
import com.aldisued.iot.monitoring.repository.SensorRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class AlertService {

  public static final String ALERTS_TOPIC = "alerts";
  private final AlertRepository alertRepository;
  private final AlertMapper alertMapper;
  private final SensorRepository sensorRepository;
  private final KafkaTemplate<String, AlertDto> kafkaTemplate;

  public AlertService(AlertRepository alertRepository, AlertMapper alertMapper, SensorRepository sensorRepository,
                      KafkaTemplate<String, AlertDto> kafkaTemplate) {
    this.alertRepository = alertRepository;
    this.alertMapper = alertMapper;
    this.sensorRepository = sensorRepository;
    this.kafkaTemplate = kafkaTemplate;
  }

  @Transactional
  public Alert saveAlert(AlertDto alertDto) {
    Sensor sensor = sensorRepository.findById(alertDto.sensorId())
            .orElseThrow(() -> new EntityNotFoundException(
                    "Sensor not found: " + alertDto.sensorId()));
    Alert alert = alertMapper.toEntity(alertDto, sensor);
    Alert saved = alertRepository.save(alert);
    kafkaTemplate.send(ALERTS_TOPIC, alertDto);
    return saved;
  }

  @Transactional(readOnly = true)
  public Optional<AlertDto> findLastAlertBySensorId(UUID sensorId) {
    return alertRepository.findFirstBySensor_IdOrderByTimestampDesc(sensorId)
        .map(alert -> new AlertDto(
            alert.getSensor().getId(),
            alert.getMessage(),
            alert.getTimestamp()
        ));
  }
}
