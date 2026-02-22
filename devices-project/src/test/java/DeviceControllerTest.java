import com.fasterxml.jackson.databind.ObjectMapper;
import org.devices.DeviceApi;
import org.devices.entity.enums.DeviceState;
import org.devices.utils.dto.DeviceDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = DeviceApi.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DeviceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(username = "admin", roles = {"USER"})
    void createDevice_shouldReturn201() throws Exception {
        DeviceDTO dto = new DeviceDTO();
        dto.setName("Test Phone");
        dto.setBrand("Samsung");
        dto.setState(DeviceState.AVAILABLE);
        mockMvc.perform(post("/api/devices/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Test Phone"))
                .andExpect(jsonPath("$.id").exists());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"USER"})
    void getAllDevices_shouldReturnList() throws Exception {
        mockMvc.perform(get("/api/devices")
                        .param("size", "5")
                        .param("sort", "creationTime,desc"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"USER"})
    void updateDeviceName_whenInUse_shouldReturn400() throws Exception {
        DeviceDTO createDto = new DeviceDTO();
        createDto.setName("InUseTest");
        createDto.setBrand("Brand");
        createDto.setState(DeviceState.AVAILABLE);

        String deviceId = createDevice();
        mockMvc.perform(put("/api/devices/update/" + deviceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"state\":\"IN_USE\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/devices/update/" + deviceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Forbidden Name\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Cannot update name or brand for in-use device"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"USER"})
    void deleteInUseDevice_shouldReturn400() throws Exception {
        String deviceId = createDevice();
        mockMvc.perform(get("/api/devices/" + deviceId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("AVAILABLE"));

        setDeviceToInUse(deviceId);
        mockMvc.perform(delete("/api/devices/" + deviceId))
                .andExpect(status().is4xxClientError());
    }

    private String createDevice() throws Exception {
        DeviceDTO dto = new DeviceDTO();
        dto.setName("Helper-" + UUID.randomUUID());
        dto.setBrand("HelperBrand");
        dto.setState(DeviceState.AVAILABLE);

        String response = mockMvc.perform(post("/api/devices/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).path("id").asText();
    }

    private void setDeviceToInUse(String deviceId) throws Exception {
        mockMvc.perform(put("/api/devices/update/" + deviceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"state\":\"IN_USE\"}"))
                .andExpect(status().isOk());
    }
}