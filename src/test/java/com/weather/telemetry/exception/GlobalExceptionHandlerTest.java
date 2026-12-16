package com.weather.telemetry.exception;

import com.weather.telemetry.service.StationService;
import com.weather.telemetry.service.TelemetryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StationService stationService;

    @MockitoBean
    private TelemetryService telemetryService;

    @Test
    void malformedJsonReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/stations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{not json"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    void missingQueryParameterReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/stations/ST-01/summary"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unparsableDateReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/stations/ST-01/summary")
                        .param("from", "yesterday")
                        .param("to", "2026-12-16T10:00:00Z"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unknownPathReturnsNotFound() throws Exception {
        mockMvc.perform(get("/nope"))
                .andExpect(status().isNotFound());
    }

    @Test
    void unsupportedMethodReturnsMethodNotAllowed() throws Exception {
        mockMvc.perform(delete("/api/v1/stations"))
                .andExpect(status().isMethodNotAllowed());
    }

    @Test
    void validationFailureListsInvalidFields() throws Exception {
        mockMvc.perform(post("/api/v1/stations/ST-01/readings/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"readings\":[]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"))
                .andExpect(jsonPath("$.detail").value("readings: must not be empty"));
    }

    @Test
    void unexpectedErrorStillReturnsInternalServerError() throws Exception {
        when(stationService.listAll()).thenThrow(new IllegalStateException("boom"));

        mockMvc.perform(get("/api/v1/stations"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value("An unexpected error occurred"));
    }
}
