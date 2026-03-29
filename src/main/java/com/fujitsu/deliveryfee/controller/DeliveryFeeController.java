package com.fujitsu.deliveryfee.controller;

import com.fujitsu.deliveryfee.domain.City;
import com.fujitsu.deliveryfee.domain.VehicleType;
import com.fujitsu.deliveryfee.dto.DeliveryFeeResponse;
import com.fujitsu.deliveryfee.service.DeliveryFeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/delivery-fee")
public class DeliveryFeeController {

    private final DeliveryFeeService deliveryFeeService;

    public DeliveryFeeController(DeliveryFeeService deliveryFeeService) {
        this.deliveryFeeService = deliveryFeeService;
    }

    @Operation(
            summary = "Calculate delivery fee for a city and vehicle type",
            description = "Returns a detailed DeliveryFeeResponse including base fee and weather-based fees"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Delivery fee calculated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid city or vehicle type provided"),
            @ApiResponse(responseCode = "500", description = "Unexpected server error")
    })
    @GetMapping
    public ResponseEntity<?> getDeliveryFee(
            @Parameter(description = "City for delivery (e.g., TALLINN, TARTU, PÄRNU)")
            @RequestParam("city") String cityStr,
            @Parameter(description = "Vehicle type used for delivery (e.g., BIKE, CAR, SCOOTER)")
            @RequestParam("vehicleType") String vehicleTypeStr) {

        try {
            // Convert input strings to enum values
            City city = City.valueOf(cityStr.toUpperCase());
            VehicleType vehicleType = VehicleType.valueOf(vehicleTypeStr.toUpperCase());

            // Calculate delivery fee
            DeliveryFeeResponse fee = deliveryFeeService.calculateDeliveryFee(city, vehicleType);

            return ResponseEntity.ok(fee);

        } catch (IllegalArgumentException e) {
            // Invalid enum conversion
            return ResponseEntity.badRequest().body("Invalid city or vehicle type");
        } catch (Exception e) {
            // Any other unexpected error
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }
}