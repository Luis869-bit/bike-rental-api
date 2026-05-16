package com.ceiba.bikerental.application.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RentalResponse {

    private Long rentalId;
    private String customerName;
    private String bikeCode;
    private Double totalCost;
    private Integer realHours;
    private boolean fined;
}