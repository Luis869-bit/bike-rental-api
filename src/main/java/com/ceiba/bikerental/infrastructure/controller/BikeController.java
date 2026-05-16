package com.ceiba.bikerental.infrastructure.controller;

import com.ceiba.bikerental.application.service.BikeService;
import com.ceiba.bikerental.domain.enums.BikeType;
import com.ceiba.bikerental.infrastructure.persistence.entity.BikeEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bikes")
@RequiredArgsConstructor
public class BikeController {

    private final BikeService bikeService;

    @GetMapping("/available")
    public List<BikeEntity> availableBikes(
            @RequestParam(required = false) BikeType type
    ) {

        return bikeService.getAvailableBikes(type);
    }
}