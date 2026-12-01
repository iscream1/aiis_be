package com.aldisued.iot.monitoring.mapper;

import com.aldisued.iot.monitoring.dto.AlertDto;
import com.aldisued.iot.monitoring.entity.Alert;
import com.aldisued.iot.monitoring.entity.Sensor;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AlertMapper {

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "sensor", source = "sensor")
  Alert toEntity(AlertDto dto, Sensor sensor);

  @Mapping(target = "sensorId", source = "sensor.id")
  AlertDto toDto(Alert entity);
}
