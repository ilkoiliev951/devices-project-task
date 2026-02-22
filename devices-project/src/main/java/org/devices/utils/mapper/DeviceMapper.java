package org.devices.utils.mapper;

import org.devices.entity.Device;
import org.devices.utils.dto.DeviceDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DeviceMapper {
    @Mapping(target = "creationTime", ignore = true)
    Device toEntity(DeviceDTO dto);
    DeviceDTO toDTO(Device entity);
}
