package com.weather.telemetry.service;

import com.weather.telemetry.domain.Station;
import com.weather.telemetry.dto.StationResponse;
import com.weather.telemetry.repository.StationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StationServiceTest {

    @Mock
    private StationRepository stationRepository;

    @InjectMocks
    private StationService stationService;

    @Test
    void listAllUsesTheCodeOrderedRepositoryQuery() {
        when(stationRepository.findAllByOrderByCodeAsc()).thenReturn(List.of(
                new Station("ST-01", "Alpine", 46.5, 7.9, 1500.0),
                new Station("ST-02", "Valley", 45.0, 8.0, 500.0)
        ));

        List<StationResponse> stations = stationService.listAll();

        assertThat(stations).extracting(StationResponse::code).containsExactly("ST-01", "ST-02");
        verify(stationRepository).findAllByOrderByCodeAsc();
    }
}
