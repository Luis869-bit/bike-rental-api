package com.ceiba.bikerental.application.service;

import com.ceiba.bikerental.domain.enums.BikeStatus;
import com.ceiba.bikerental.domain.enums.BikeType;
import com.ceiba.bikerental.infrastructure.persistence.entity.BikeEntity;
import com.ceiba.bikerental.infrastructure.persistence.repository.BikeJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BikeService {

    private final BikeJpaRepository bikeRepository;

    public List<BikeEntity> getAvailableBikes(BikeType type) {

        if (type != null) {
            return bikeRepository.findByStatusAndType(
                    BikeStatus.DISPONIBLE,
                    type
            );
        }

        return bikeRepository.findByStatus(BikeStatus.DISPONIBLE);
    }
}