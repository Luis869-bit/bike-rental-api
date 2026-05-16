package com.ceiba.bikerental.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateRentalRequest {

    @NotBlank
    private String bikeCode;

    @NotBlank
    private String customerName;

    @NotNull
    private Integer estimatedHours;
}