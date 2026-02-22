import org.devices.entity.Device;
import org.devices.entity.enums.DeviceState;
import org.devices.exceptions.DeviceInUseException;
import org.devices.exceptions.DeviceNotFoundException;
import org.devices.repository.DeviceRepository;
import org.devices.service.DeviceServiceImpl;
import org.devices.utils.dto.DeviceDTO;
import org.devices.utils.dto.DeviceUpdateDTO;
import org.devices.utils.mapper.DeviceMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeviceServiceTest {

    @Mock
    private DeviceRepository repository;

    @Mock
    private DeviceMapper mapper;

    @InjectMocks
    private DeviceServiceImpl service;

    private Device device;
    private DeviceDTO dto;
    private UUID id;

    @BeforeEach
    void setUp() {
        id = UUID.randomUUID();
        device = new Device();
        device.setId(id);
        device.setName("Test Device");
        device.setBrand("TestBrand");
        device.setState(DeviceState.AVAILABLE);

        dto = new DeviceDTO();
        dto.setId(id);
        dto.setName("Test Device");
        dto.setBrand("TestBrand");
        dto.setState(DeviceState.AVAILABLE);
    }

    @Test
    void createDevice_shouldSaveAndReturnDto() {
        when(mapper.toEntity(any(DeviceDTO.class))).thenReturn(device);
        when(repository.save(any(Device.class))).thenReturn(device);
        when(mapper.toDTO(any(Device.class))).thenReturn(dto);

        DeviceDTO result = service.create(dto);

        assertThat(result).isEqualTo(dto);
        verify(repository).save(device);
    }

    @Test
    void findById_shouldReturnDto_whenFound() {
        when(repository.findById(id)).thenReturn(Optional.of(device));
        when(mapper.toDTO(device)).thenReturn(dto);

        DeviceDTO result = service.findById(id);
        assertThat(result).isEqualTo(dto);
    }

    @Test
    void findById_shouldThrowNotFound_whenNotExists() {
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(DeviceNotFoundException.class)
                .hasMessageContaining(id.toString());
    }

    @Test
    void update_shouldThrowException_whenInUseAndNameChanged() {
        device.setState(DeviceState.IN_USE);
        when(repository.findById(id)).thenReturn(Optional.of(device));

        DeviceUpdateDTO update = new DeviceUpdateDTO();
        update.setName("New Name");

        assertThatThrownBy(() -> service.update(id, update))
                .isInstanceOf(DeviceInUseException.class)
                .hasMessage("Cannot update name or brand for in-use device");
    }

    @Test
    void delete_shouldThrowException_whenInUse() {
        device.setState(DeviceState.IN_USE);
        when(repository.findById(id)).thenReturn(Optional.of(device));

        assertThatThrownBy(() -> service.delete(id))
                .isInstanceOf(DeviceInUseException.class)
                .hasMessage("Cannot delete in-use device");
    }
}