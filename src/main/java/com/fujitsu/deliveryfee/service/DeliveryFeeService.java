package com.fujitsu.deliveryfee.service;

import com.fujitsu.deliveryfee.domain.City;
import com.fujitsu.deliveryfee.domain.VehicleType;
import com.fujitsu.deliveryfee.dto.DeliveryFeeResponse;

import java.math.BigDecimal;

public interface DeliveryFeeService {
    DeliveryFeeResponse calculateDeliveryFee(City city, VehicleType vehicleType) throws Exception;
}
