# Fujitsu Delivery Fee Service

## Overview

This project is a **food delivery fee calculation service** built in **Java** using the **Spring Framework**. It calculates delivery fees for food couriers based on city, vehicle type, and weather conditions, and exposes a **REST API** to retrieve these fees. Weather data is imported periodically from the Estonian Environment Agency via a scheduled task.

---

## Technologies Used

- **Java 21** – Core programming language
- **Spring Boot** – Application framework
    - Spring Web (REST controllers)
    - Spring Data JPA (database access)
    - Spring Scheduler (cron jobs)
- **H2 Database** – Embedded relational database for storing weather data
- **JUnit 5 & Mockito** – Unit testing framework
- **Maven** – Build and dependency management
- **Swagger/OpenAPI** – REST API documentation

---

## Project Structure

```
src/
├─ main/
│  ├─ java/com/fujitsu/deliveryfee/
│  │  ├─ config/       # Spring and app configuration
│  │  ├─ controller/   # REST controllers
│  │  ├─ domain/       # Domain/enums: City, VehicleType, WeatherObservation
│  │  ├─ dto/          # Data Transfer Objects (DeliveryFeeResponse)
│  │  ├─ exception/    # Custom exceptions & global exception handling
│  │  ├─ repository/   # Spring Data repositories
│  │  ├─ scheduler/    # Scheduled tasks (weather import cron job)
│  │  ├─ service/      # Business logic and service implementations
│  └─ resources/
│     ├─ application.properties  # Configuration (DB, scheduler, etc.)
└─ test/
   └─ java/com/fujitsu/deliveryfee/
   ├─ DeliveryFeeControllerTest.java
   ├─ DeliveryFeeServiceTest.java
   └─ WeatherRepositoryTest.java
```

---

## Core Modules

### 1. Controller
**`DeliveryFeeController`**
- Exposes REST endpoint: `/api/delivery-fee`
- Accepts `city` and `vehicleType` as request parameters
- Returns a JSON response containing calculated delivery fees
- Handles invalid input and unexpected exceptions

### 2. Service
**`DeliveryFeeService` / `DeliveryFeeServiceImpl`**
- Core business logic for calculating delivery fees
- Calculates base fees by city and vehicle type
- Adds extra fees based on:
    - Air temperature
    - Wind speed
    - Weather phenomenon
- Throws `ForbiddenVehicleUsageException` when a vehicle type cannot operate under certain weather conditions

### 3. Domain
- **`City`** – Enum: `TALLINN`, `TARTU`, `PÄRNU`
- **`VehicleType`** – Enum: `CAR`, `SCOOTER`, `BIKE`
- **`WeatherObservation`** – Entity storing weather station, air temperature, wind speed, phenomenon, and timestamp

### 4. Repository
**`WeatherObservationRepository`**
- Provides database access for `WeatherObservation` entities
- Uses Spring Data JPA

### 5. Scheduler
**`WeatherImportScheduler`**
- Fetches weather data from the Estonian Environment Agency XML feed
- Default cron: `HH:15:00` every hour (configurable in `application.properties`)
- Stores all imported data in H2 database (history preserved)

### 6. DTO
**`DeliveryFeeResponse`**
- Contains detailed delivery fee breakdown:
    - `baseFee`
    - `airTemperatureFee`
    - `windSpeedFee`
    - `weatherPhenomenonFee`
    - `totalFee`
    - `city`, `vehicleType`, `weatherTimestamp`

---

## How to Run the Service

1. **Clone the repository**
```bash
git clone https://github.com/vpaabo/fujitsu-test-task.git
cd fujitsu-test-task
```

2. **Build the project with Maven**
```bash
mvn clean install
```

3. **Run the Spring Boot application**
```bash
mvn spring-boot:run
```

4. **Access REST API**

* Endpoint: `GET /api/delivery-fee`
* Example request:

````GET http://localhost:8080/api/delivery-fee?city=TARTU&vehicleType=BIKE````

* Example response:

```JSON
{
  "city": "TARTU",
  "vehicleType": "BIKE",
  "baseFee": 2.5,
  "airTemperatureFee": 0.5,
  "windSpeedFee": 0,
  "weatherPhenomenonFee": 1,
  "totalFee": 4,
  "weatherTimestamp": "2026-03-29T22:09:17"
}
```

## Testing

* Unit tests located under `src/test/java/com/fujitsu/deliveryfee/`

* Run tests:
````bash
mvn test
````

## Notes

* H2 database persists data in data/weatherdb.mv.db
* Scheduler ensures the latest weather data is available for fee calculations
* All exceptions return meaningful error messages for API consumers