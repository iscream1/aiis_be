package com.aldisued.iot.monitoring.mapper;

import com.aldisued.iot.monitoring.dto.SensorDto;
import com.aldisued.iot.monitoring.dto.SensorReadingDto;
import com.aldisued.iot.monitoring.entity.Sensor;
import com.aldisued.iot.monitoring.entity.SensorReading;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface SensorMapper {

  @Mapping(target = "id", ignore = true)
  Sensor toEntity(SensorDto dto);

  SensorDto toDto(Sensor entity);
}
