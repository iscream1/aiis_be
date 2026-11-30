package com.aldisued.iot.monitoring.service;

import com.aldisued.iot.monitoring.dto.SensorDto;
import com.aldisued.iot.monitoring.entity.Sensor;
import com.aldisued.iot.monitoring.mapper.SensorMapper;
import com.aldisued.iot.monitoring.repository.SensorRepository;
import io.micrometer.common.util.StringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SensorService {

  private final SensorRepository sensorRepository;
  private final SensorMapper sensorMapper;

  public SensorService(SensorRepository sensorRepository, SensorMapper sensorMapper) {
    this.sensorRepository = sensorRepository;
    this.sensorMapper = sensorMapper;
  }

  @Transactional
  public Sensor saveSensor(SensorDto sensor) {
    if (StringUtils.isBlank(sensor.name())) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No sensor name provided!");
    }
    if (sensorRepository.findByName(sensor.name()).isPresent()) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Sensor with the provided name already exists: " + sensor.name());
    }
    return sensorRepository.save(sensorMapper.toEntity(sensor));
  }
}
