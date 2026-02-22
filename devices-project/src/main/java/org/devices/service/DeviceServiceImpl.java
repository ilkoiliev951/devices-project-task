package org.devices.service;

import lombok.RequiredArgsConstructor;
import org.devices.entity.Device;
import org.devices.entity.enums.DeviceState;
import org.devices.exceptions.DeviceInUseException;
import org.devices.exceptions.DeviceNotFoundException;
import org.devices.repository.DeviceRepository;
import org.devices.utils.dto.DeviceDTO;
import org.devices.utils.dto.DeviceUpdateDTO;
import org.devices.utils.mapper.DeviceMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DeviceServiceImpl {
    private final DeviceRepository repository;
    private final DeviceMapper mapper;

    @Transactional
    public DeviceDTO create(DeviceDTO dto) {
        Device device = mapper.toEntity(dto);
        device.setState(dto.getState());
        return mapper.toDTO(repository.save(device));
    }

    @Transactional(readOnly = true)
    public DeviceDTO findById(UUID id) {
        return repository.findById(id)
                .map(mapper::toDTO)
                .orElseThrow(() -> new DeviceNotFoundException("Device not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<DeviceDTO> findAll() {
        return repository.findAll().stream()
                .map(mapper::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DeviceDTO> findByBrand(String brand) {
        return repository.findByBrand(brand).stream()
                .map(mapper::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DeviceDTO> findByState(DeviceState state) {
        return repository.findByState(state).stream()
                .map(mapper::toDTO)
                .toList();
    }

    @Transactional
    public DeviceDTO update(UUID id, DeviceUpdateDTO updateDTO) {
        Device device = repository.findById(id)
                .orElseThrow(() -> new DeviceNotFoundException("Device not found with id: " + id));

        if (device.getState() == DeviceState.IN_USE) {
            if (updateDTO.getName() != null || updateDTO.getBrand() != null) {
                throw new DeviceInUseException("Cannot update name or brand for in-use device");
            }
        }

        if (updateDTO.getName() != null) {
            device.setName(updateDTO.getName());
        }
        if (updateDTO.getBrand() != null) {
            device.setBrand(updateDTO.getBrand());
        }
        if (updateDTO.getState() != null) {
            device.setState(updateDTO.getState());
        }
        return mapper.toDTO(repository.save(device));
    }

    @Transactional
    public void delete(UUID id) {
        Device device = repository.findById(id)
                .orElseThrow(() -> new DeviceNotFoundException("Device not found with id: " + id));

        if (device.getState() == DeviceState.IN_USE) {
            throw new DeviceInUseException("Cannot delete in-use device");
        }
        repository.delete(device);
    }
}