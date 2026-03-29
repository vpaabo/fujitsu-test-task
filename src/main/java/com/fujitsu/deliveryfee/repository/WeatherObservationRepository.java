package com.fujitsu.deliveryfee.repository;

import com.fujitsu.deliveryfee.domain.City;
import com.fujitsu.deliveryfee.domain.WeatherObservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WeatherObservationRepository extends JpaRepository<WeatherObservation, Long> {

    /**
     * Finds the latest weather observation for a given city.
     * Spring Data JPA generates the query automatically based on method name.
     */
    Optional<WeatherObservation> findFirstByCityOrderByObservationTimestampDesc(City city);
}