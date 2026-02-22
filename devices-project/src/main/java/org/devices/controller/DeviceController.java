package org.devices.controller;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.devices.entity.enums.DeviceState;
import org.devices.service.DeviceServiceImpl;
import org.devices.utils.dto.DeviceDTO;
import org.devices.utils.dto.DeviceUpdateDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/devices")
@RequiredArgsConstructor
@Tag(name = "Device API", description = "API for managing devices")
public class DeviceController {
    private final DeviceServiceImpl service;

    @PostMapping("/create")
    @Operation(summary = "Create a new device")
    @ApiResponse(responseCode = "200", description = "Device created")
    public ResponseEntity<DeviceDTO> create(@Valid @RequestBody DeviceDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(dto));
    }

    @PutMapping("/update/{id}")
    @Operation(summary = "Update an existing device (partial or full)")
    @ApiResponse(responseCode = "200", description = "Device updated")
    public ResponseEntity<DeviceDTO> update(@PathVariable UUID id, @RequestBody DeviceUpdateDTO dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @DeleteMapping("/delete/{id}")
    @Operation(summary = "Delete a device")
    @ApiResponse(responseCode = "200", description = "Device deleted")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Fetch a single device")
    @ApiResponse(responseCode = "200", description = "Device found")
    public ResponseEntity<DeviceDTO> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping
    @Operation(summary = "Fetch all devices")
    @ApiResponse(responseCode = "200", description = "List of devices")
    public ResponseEntity<List<DeviceDTO>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/brand/{brand}")
    @Operation(summary = "Fetch devices by brand")
    @ApiResponse(responseCode = "200", description = "List of devices")
    public ResponseEntity<List<DeviceDTO>> findByBrand(@PathVariable String brand) {
        return ResponseEntity.ok(service.findByBrand(brand));
    }

    @GetMapping("/state/{state}")
    @Operation(summary = "Fetch devices by state")
    @ApiResponse(responseCode = "200", description = "List of devices")
    public ResponseEntity<List<DeviceDTO>> findByState(@PathVariable DeviceState state) {
        return ResponseEntity.ok(service.findByState(state));
    }
}
