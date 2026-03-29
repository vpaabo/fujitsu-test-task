package com.fujitsu.deliveryfee;

import com.fujitsu.deliveryfee.domain.City;
import com.fujitsu.deliveryfee.domain.WeatherObservation;
import com.fujitsu.deliveryfee.repository.WeatherObservationRepository;
import com.fujitsu.deliveryfee.scheduler.WeatherImportScheduler;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class WeatherTestRunner implements CommandLineRunner {

    private final WeatherImportScheduler scheduler;
    private final WeatherObservationRepository repository;

    public WeatherTestRunner(WeatherImportScheduler scheduler, WeatherObservationRepository repository) {
        this.scheduler = scheduler;
        this.repository = repository;
    }

    @Override
    public void run(String... args) throws Exception {
        // Run the import manually
        scheduler.importWeatherData();

        // Fetch latest observation for each city
        for (City city : City.values()) {
            Optional<WeatherObservation> latest = repository
                    .findFirstByCityOrderByObservationTimestampDesc(city);
            if (latest.isPresent()) {
                WeatherObservation w = latest.get();
                System.out.println("City: " + city);
                System.out.println("Station: " + w.getStationName());
                System.out.println("Temp: " + w.getAirTemperature());
                System.out.println("Wind: " + w.getWindSpeed());
                System.out.println("Phenomenon: " + w.getWeatherPhenomenon());
                System.out.println("Timestamp: " + w.getObservationTimestamp());
                System.out.println("-------------------------------------------------");
            } else {
                System.out.println("No weather data found for " + city);
            }
        }
    }
}