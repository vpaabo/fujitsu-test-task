package com.fujitsu.deliveryfee.service;

import com.fujitsu.deliveryfee.domain.City;
import com.fujitsu.deliveryfee.domain.VehicleType;
import com.fujitsu.deliveryfee.domain.WeatherObservation;
import com.fujitsu.deliveryfee.dto.DeliveryFeeResponse;
import com.fujitsu.deliveryfee.exception.ForbiddenVehicleUsageException;
import com.fujitsu.deliveryfee.repository.WeatherObservationRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class DeliveryFeeServiceImpl implements DeliveryFeeService {

    private final WeatherObservationRepository weatherRepository;

    public DeliveryFeeServiceImpl(WeatherObservationRepository weatherRepository) {
        this.weatherRepository = weatherRepository;
    }

    @GetMapping
    public ResponseEntity<DeliveryFeeResponse> getDeliveryFee(
            @RequestParam City city,
            @RequestParam VehicleType vehicleType) throws Exception {

        DeliveryFeeResponse response = calculateDeliveryFee(city, vehicleType);
        return ResponseEntity.ok(response);
    }

    @Override
    public DeliveryFeeResponse calculateDeliveryFee(City city, VehicleType vehicle) throws Exception {

        BigDecimal baseFee = getBaseFee(city, vehicle);

        WeatherObservation weather = weatherRepository
                .findFirstByCityOrderByObservationTimestampDesc(city)
                .orElseThrow(() -> new IllegalStateException("No weather data for city " + city));

        BigDecimal airTempFee = getAirTempFee(vehicle, weather.getAirTemperature());
        BigDecimal windFee = getWindSpeedFee(vehicle, weather.getWindSpeed());
        BigDecimal phenomenonFee = getWeatherPhenomenonFee(vehicle, weather.getWeatherPhenomenon());

        BigDecimal totalFee = baseFee.add(airTempFee).add(windFee).add(phenomenonFee)
                .setScale(2, RoundingMode.HALF_UP);

        return new DeliveryFeeResponse(
                city,
                vehicle,
                baseFee,
                airTempFee,
                windFee,
                phenomenonFee,
                totalFee,
                weather.getObservationTimestamp()
        );
    }

    // --- Base Fee ---
    private BigDecimal getBaseFee(City city, VehicleType vehicle) {
        return switch (city) {
            case TALLINN -> switch (vehicle) {
                case CAR -> BigDecimal.valueOf(4.0);
                case SCOOTER -> BigDecimal.valueOf(3.5);
                case BIKE -> BigDecimal.valueOf(3.0);
            };
            case TARTU -> switch (vehicle) {
                case CAR -> BigDecimal.valueOf(3.5);
                case SCOOTER -> BigDecimal.valueOf(3.0);
                case BIKE -> BigDecimal.valueOf(2.5);
            };
            case PÄRNU -> switch (vehicle) {
                case CAR -> BigDecimal.valueOf(3.0);
                case SCOOTER -> BigDecimal.valueOf(2.5);
                case BIKE -> BigDecimal.valueOf(2.0);
            };
        };
    }

    // --- Air Temperature Extra Fee ---
    private BigDecimal getAirTempFee(VehicleType vehicle, Double temp) {
        if (vehicle == VehicleType.CAR || temp == null) return BigDecimal.ZERO;

        if (temp < -10) return BigDecimal.valueOf(1.0);
        if (temp >= -10 && temp < 0) return BigDecimal.valueOf(0.5);
        return BigDecimal.ZERO;
    }

    // --- Wind Speed Extra Fee ---
    private BigDecimal getWindSpeedFee(VehicleType vehicle, Double wind) {
        if (vehicle != VehicleType.BIKE || wind == null) return BigDecimal.ZERO;

        if (wind > 20) throw new ForbiddenVehicleUsageException("Usage of selected vehicle type is forbidden");
        if (wind >= 10) return BigDecimal.valueOf(0.5);
        return BigDecimal.ZERO;
    }

    // --- Weather Phenomenon Extra Fee ---
    private BigDecimal getWeatherPhenomenonFee(VehicleType vehicle, String phenomenon) {
        if (vehicle == VehicleType.CAR || phenomenon == null) return BigDecimal.ZERO;

        String lower = phenomenon.toLowerCase();
        if (lower.contains("glaze") || lower.contains("hail") || lower.contains("thunder")) {
            throw new ForbiddenVehicleUsageException("Usage of selected vehicle type is forbidden");
        }
        if (lower.contains("snow") || lower.contains("sleet")) return BigDecimal.valueOf(1.0);
        if (lower.contains("rain")) return BigDecimal.valueOf(0.5);
        return BigDecimal.ZERO;
    }
}