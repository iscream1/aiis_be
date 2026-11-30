package com.aldisued.iot.monitoring.mapper;

import com.aldisued.iot.monitoring.dto.SensorReadingDto;
import com.aldisued.iot.monitoring.entity.Sensor;
import com.aldisued.iot.monitoring.entity.SensorReading;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface SensorReadingMapper {

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "sensor", source = "sensor")
  SensorReading toEntity(SensorReadingDto dto, Sensor sensor);

  @Mapping(target = "sensorId", source = "sensor.id")
  SensorReadingDto toDto(SensorReading entity);
}
