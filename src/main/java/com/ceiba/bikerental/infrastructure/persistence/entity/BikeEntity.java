package com.ceiba.bikerental.infrastructure.persistence.entity;

import com.ceiba.bikerental.domain.enums.BikeStatus;
import com.ceiba.bikerental.domain.enums.BikeType;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "bikes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BikeEntity {

    @Id
    private String code;

    @Enumerated(EnumType.STRING)
    private BikeType type;

    @Enumerated(EnumType.STRING)
    private BikeStatus status;
}