package com.fujitsu.deliveryfee;


import com.fujitsu.deliveryfee.domain.City;
import com.fujitsu.deliveryfee.domain.VehicleType;
import com.fujitsu.deliveryfee.domain.WeatherObservation;
import com.fujitsu.deliveryfee.dto.DeliveryFeeResponse;
import com.fujitsu.deliveryfee.exception.ForbiddenVehicleUsageException;
import com.fujitsu.deliveryfee.repository.WeatherObservationRepository;
import com.fujitsu.deliveryfee.service.DeliveryFeeService;
import com.fujitsu.deliveryfee.service.DeliveryFeeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class DeliveryFeeServiceTest {

    private WeatherObservationRepository weatherRepository;
    private DeliveryFeeService deliveryFeeService;

    @BeforeEach
    void setUp() {
        weatherRepository = mock(WeatherObservationRepository.class);
        deliveryFeeService = new DeliveryFeeServiceImpl(weatherRepository);
    }

    @Test
    void shouldCalculateCorrectFee_ForTartuBike() throws Exception {

        WeatherObservation weather = new WeatherObservation();
        weather.setCity(City.TARTU);
        weather.setAirTemperature(-2.1);
        weather.setWindSpeed(4.7);
        weather.setWeatherPhenomenon("Light snow shower");
        weather.setObservationTimestamp(LocalDateTime.now());

        when(weatherRepository
                .findFirstByCityOrderByObservationTimestampDesc(City.TARTU))
                .thenReturn(Optional.of(weather));

        DeliveryFeeResponse result = deliveryFeeService
                .calculateDeliveryFee(City.TARTU, VehicleType.BIKE);

        assertThat(result.totalFee())
                .isEqualByComparingTo("4.00");
    }

    @Test
    void shouldThrowException_WhenBikeWindTooStrong() {

        WeatherObservation weather = new WeatherObservation();
        weather.setCity(City.TALLINN);
        weather.setAirTemperature(5.0);
        weather.setWindSpeed(25.0);
        weather.setWeatherPhenomenon("Clear");

        when(weatherRepository
                .findFirstByCityOrderByObservationTimestampDesc(City.TALLINN))
                .thenReturn(Optional.of(weather));

        assertThatThrownBy(() ->
                deliveryFeeService.calculateDeliveryFee(City.TALLINN, VehicleType.BIKE)
        ).isInstanceOf(ForbiddenVehicleUsageException.class)
                .hasMessageContaining("forbidden");
    }
}