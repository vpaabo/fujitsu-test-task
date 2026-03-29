package com.fujitsu.deliveryfee;


import com.fujitsu.deliveryfee.domain.City;
import com.fujitsu.deliveryfee.domain.WeatherObservation;
import com.fujitsu.deliveryfee.repository.WeatherObservationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;


@DataJpaTest
class WeatherRepositoryTest {

    @Autowired
    private WeatherObservationRepository weatherRepository;

    @Test
    void shouldSaveAndRetrieveLatestWeather() {

        WeatherObservation older = new WeatherObservation();
        older.setCity(City.TALLINN);
        older.setAirTemperature(1.0);
        older.setObservationTimestamp(LocalDateTime.now().minusHours(1));

        WeatherObservation newer = new WeatherObservation();
        newer.setCity(City.TALLINN);
        newer.setAirTemperature(5.0);
        newer.setObservationTimestamp(LocalDateTime.now());

        weatherRepository.save(older);
        weatherRepository.save(newer);

        WeatherObservation result =
                weatherRepository
                        .findFirstByCityOrderByObservationTimestampDesc(City.TALLINN)
                        .orElseThrow();

        assertThat(result.getAirTemperature()).isEqualTo(5.0);
    }
}