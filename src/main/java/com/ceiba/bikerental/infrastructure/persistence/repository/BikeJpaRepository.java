package com.ceiba.bikerental.infrastructure.persistence.repository;

import com.ceiba.bikerental.domain.enums.BikeStatus;
import com.ceiba.bikerental.domain.enums.BikeType;
import com.ceiba.bikerental.infrastructure.persistence.entity.BikeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BikeJpaRepository extends JpaRepository<BikeEntity, String> {

    List<BikeEntity> findByStatus(BikeStatus status);

    List<BikeEntity> findByStatusAndType(BikeStatus status, BikeType type);
}