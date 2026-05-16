package com.ceiba.bikerental.infrastructure.controller;

import com.ceiba.bikerental.application.dto.CreateRentalRequest;
import com.ceiba.bikerental.application.dto.RentalResponse;
import com.ceiba.bikerental.application.service.RentalService;
import com.ceiba.bikerental.infrastructure.persistence.entity.RentalEntity;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List; // Agregado para soportar el listado del historial

@RestController
@RequestMapping("/rentals")
@RequiredArgsConstructor
public class RentalController {

    private final RentalService rentalService;

    @GetMapping
    public String testRental() {
        return "Rental endpoint funcionando";
    }

    @PostMapping
    public RentalEntity startRental(@RequestBody @Valid CreateRentalRequest request) {
        return rentalService.startRental(request);
    }

    @PutMapping("/{id}/finish")
    public RentalResponse finishRental(@PathVariable Long id) {
        return rentalService.finishRental(id);
    }

    @GetMapping("/history/{bikeCode}")
    public List<RentalEntity> history(@PathVariable String bikeCode) {
        return rentalService.getBikeHistory(bikeCode);
    }
}