package com.fujitsu.deliveryfee.scheduler;

import com.fujitsu.deliveryfee.domain.City;
import com.fujitsu.deliveryfee.domain.WeatherObservation;
import com.fujitsu.deliveryfee.repository.WeatherObservationRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.w3c.dom.*;
import javax.xml.parsers.*;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Component
public class WeatherImportScheduler {

    private final WeatherObservationRepository repository;

    private static final String WEATHER_URL = "https://www.ilmateenistus.ee/ilma_andmed/xml/observations.php";

    public WeatherImportScheduler(WeatherObservationRepository repository) {
        this.repository = repository;
    }

    /**
     * Cron job to import weather data every hour at HH:15:00 by default.
     */
    @Scheduled(cron = "${scheduler.weather-import.cron:0 15 * * * *}") // configurable via application.properties
    public void importWeatherData() {
        try {
            List<WeatherObservation> observations = fetchWeatherObservations();
            repository.saveAll(observations);
            System.out.println("Imported " + observations.size() + " weather observations.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private List<WeatherObservation> fetchWeatherObservations() throws Exception {
        List<WeatherObservation> result = new ArrayList<>();

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(new URL(WEATHER_URL).openStream());
        doc.getDocumentElement().normalize();

        Element root = doc.getDocumentElement();
        long epochSeconds = Long.parseLong(root.getAttribute("timestamp"));
        LocalDateTime observationTime = LocalDateTime.ofEpochSecond(epochSeconds, 0, ZoneOffset.UTC);

        NodeList stationList = doc.getElementsByTagName("station");

        for (int i = 0; i < stationList.getLength(); i++) {
            Element station = (Element) stationList.item(i);

            String name = getTagValue("name", station);
            if (name == null) continue; // skip invalid station

            String wmo = getTagValue("wmocode", station);
            Double temp = parseDouble(getTagValue("airtemperature", station));
            Double wind = parseDouble(getTagValue("windspeed", station));
            String phenomenon = getTagValue("phenomenon", station);

            WeatherObservation obs = new WeatherObservation();
            obs.setStationName(name);
            obs.setWmoCode(wmo);
            obs.setAirTemperature(temp);
            obs.setWindSpeed(wind);
            obs.setWeatherPhenomenon(phenomenon);
            obs.setObservationTimestamp(observationTime);

            // assign city
            if (name.contains("Harku")) obs.setCity(City.TALLINN);
            else if (name.contains("Tõravere")) obs.setCity(City.TARTU);
            else if (name.contains("Pärnu")) obs.setCity(City.PÄRNU);
            else continue;

            result.add(obs);
        }

        return result;
    }

    private String getTagValue(String tag, Element element) {
        NodeList nodes = element.getElementsByTagName(tag);
        if (nodes.getLength() == 0) return null;
        return nodes.item(0).getTextContent();
    }

    private Double parseDouble(String str) {
        try { return Double.parseDouble(str); } catch (Exception e) { return null; }
    }

    private LocalDateTime parseDate(String str) {
        try {
            return LocalDateTime.parse(str, DateTimeFormatter.ISO_DATE_TIME);
        } catch (Exception e) {
            return LocalDateTime.now();
        }
    }
}