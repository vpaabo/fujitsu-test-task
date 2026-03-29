package com.fujitsu.deliveryfee.dto;

import com.fujitsu.deliveryfee.domain.City;
import com.fujitsu.deliveryfee.domain.VehicleType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record DeliveryFeeResponse(
        City city,
        VehicleType vehicleType,
        BigDecimal baseFee,
        BigDecimal airTemperatureFee,
        BigDecimal windSpeedFee,
        BigDecimal weatherPhenomenonFee,
        BigDecimal totalFee,
        LocalDateTime weatherTimestamp
) {}