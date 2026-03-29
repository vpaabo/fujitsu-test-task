package com.fujitsu.deliveryfee;

import com.fujitsu.deliveryfee.controller.DeliveryFeeController;
import com.fujitsu.deliveryfee.domain.City;
import com.fujitsu.deliveryfee.domain.VehicleType;
import com.fujitsu.deliveryfee.dto.DeliveryFeeResponse;
import com.fujitsu.deliveryfee.service.DeliveryFeeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DeliveryFeeController.class)
class DeliveryFeeControllerTest {

    @Autowired
    private MockMvc mockMvc;


    @MockitoBean
    private DeliveryFeeService deliveryFeeService;

    @Test
    void shouldReturnDeliveryFee() throws Exception {

        DeliveryFeeResponse response = new DeliveryFeeResponse(
                City.TARTU,
                VehicleType.BIKE,
                new BigDecimal("2.50"),  // baseFee
                new BigDecimal("0.50"),  // airTemperatureFee
                BigDecimal.ZERO,         // windSpeedFee
                new BigDecimal("1.00"),  // weatherPhenomenonFee
                new BigDecimal("4.00"),  // totalFee
                LocalDateTime.now()
        );

        when(deliveryFeeService.calculateDeliveryFee(
                City.TARTU, VehicleType.BIKE))
                .thenReturn(response);

        mockMvc.perform(get("/api/delivery-fee")
                        .param("city", "TARTU")
                        .param("vehicleType", "BIKE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalFee").value(4.00));
    }
}