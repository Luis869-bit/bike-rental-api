package com.ceiba.bikerental.infrastructure.config;

import com.ceiba.bikerental.domain.enums.BikeStatus;
import com.ceiba.bikerental.domain.enums.BikeType;
import com.ceiba.bikerental.infrastructure.persistence.entity.BikeEntity;
import com.ceiba.bikerental.infrastructure.persistence.repository.BikeJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final BikeJpaRepository bikeRepository;

    @Override
    public void run(String... args) {

        if (bikeRepository.count() == 0) {

            bikeRepository.save(BikeEntity.builder()
                    .code("BIC-001")
                    .type(BikeType.URBANA)
                    .status(BikeStatus.DISPONIBLE)
                    .build());

            bikeRepository.save(BikeEntity.builder()
                    .code("BIC-002")
                    .type(BikeType.MONTANA)
                    .status(BikeStatus.DISPONIBLE)
                    .build());

            bikeRepository.save(BikeEntity.builder()
                    .code("BIC-003")
                    .type(BikeType.ELECTRICA)
                    .status(BikeStatus.DISPONIBLE)
                    .build());

            bikeRepository.save(BikeEntity.builder()
                    .code("BIC-004")
                    .type(BikeType.MONTANA)
                    .status(BikeStatus.EN_MANTENIMIENTO)
                    .build());

            bikeRepository.save(BikeEntity.builder()
                    .code("BIC-005")
                    .type(BikeType.URBANA)
                    .status(BikeStatus.DISPONIBLE)
                    .build());
        }
    }
}