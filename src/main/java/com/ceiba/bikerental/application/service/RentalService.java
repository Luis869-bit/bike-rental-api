package com.ceiba.bikerental.application.service;

import com.ceiba.bikerental.application.dto.CreateRentalRequest;
import com.ceiba.bikerental.application.dto.RentalResponse;
import com.ceiba.bikerental.domain.enums.BikeStatus;
import com.ceiba.bikerental.domain.enums.BikeType;
import com.ceiba.bikerental.domain.exception.BusinessException;
import com.ceiba.bikerental.infrastructure.persistence.entity.BikeEntity;
import com.ceiba.bikerental.infrastructure.persistence.entity.RentalEntity;
import com.ceiba.bikerental.infrastructure.persistence.repository.BikeJpaRepository;
import com.ceiba.bikerental.infrastructure.persistence.repository.RentalJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.time.Duration;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class RentalService {

    private final BikeJpaRepository bikeRepository;
    private final RentalJpaRepository rentalRepository;

    public RentalEntity startRental(CreateRentalRequest request) {

        BikeEntity bike = bikeRepository.findById(request.getBikeCode())
                .orElseThrow(() -> new BusinessException("Bike not found"));

        if (bike.getStatus() != BikeStatus.DISPONIBLE) {
            throw new BusinessException("Bike is not available");
        }

        bike.setStatus(BikeStatus.ALQUILADA);

        RentalEntity rental = RentalEntity.builder()
                .customerName(request.getCustomerName())
                .startTime(LocalDateTime.now())
                .estimatedHours(request.getEstimatedHours())
                .bike(bike)
                .fined(false)
                .build();

        bikeRepository.save(bike);

        return rentalRepository.save(rental);
    }
    
    public List<RentalEntity> getBikeHistory(String bikeCode) {

        return rentalRepository.findByBikeCode(bikeCode);
    }

    public RentalResponse finishRental(Long rentalId) {

        RentalEntity rental = rentalRepository.findByIdAndEndTimeIsNull(rentalId)
                .orElseThrow(() -> new BusinessException("Rental not found or already finished"));

        LocalDateTime endTime = LocalDateTime.now();

        rental.setEndTime(endTime);

        long minutes = Duration.between(rental.getStartTime(), endTime).toMinutes();

        int realHours = (int) Math.ceil(minutes / 60.0);

        if (realHours == 0) {
            realHours = 1;
        }

        rental.setRealHours(realHours);

        double hourlyRate = getHourlyRate(rental.getBike().getType());

        double baseCost = realHours * hourlyRate;

        int delayedHours = realHours - rental.getEstimatedHours();

        double fine = 0;

        if (delayedHours > 0) {

            fine = delayedHours * (hourlyRate * 0.5);

            rental.setFined(true);
        }

        double total = baseCost + fine;

        rental.setTotalCost(total);

        BikeEntity bike = rental.getBike();

        bike.setStatus(BikeStatus.DISPONIBLE);

        bikeRepository.save(bike);

        rentalRepository.save(rental);

        return RentalResponse.builder()
                .rentalId(rental.getId())
                .customerName(rental.getCustomerName())
                .bikeCode(bike.getCode())
                .realHours(realHours)
                .totalCost(total)
                .fined(rental.getFined())
                .build();
    }

    private double getHourlyRate(BikeType type) {

        return switch (type) {
            case URBANA -> 3500;
            case MONTANA -> 5000;
            case ELECTRICA -> 7500;
        };
    }
}