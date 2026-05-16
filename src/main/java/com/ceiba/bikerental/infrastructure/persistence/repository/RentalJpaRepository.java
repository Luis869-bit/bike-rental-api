package com.ceiba.bikerental.infrastructure.persistence.repository;

import com.ceiba.bikerental.infrastructure.persistence.entity.RentalEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RentalJpaRepository extends JpaRepository<RentalEntity, Long> {

    List<RentalEntity> findByBikeCode(String bikeCode);

    Optional<RentalEntity> findByIdAndEndTimeIsNull(Long id);
}