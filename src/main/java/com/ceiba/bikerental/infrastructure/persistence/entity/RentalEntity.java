package com.ceiba.bikerental.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "rentals")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RentalEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String customerName;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Integer estimatedHours;

    private Integer realHours;

    private Double totalCost;

    private Boolean fined;


    @ManyToOne
    @JoinColumn(name = "bike_code")
    private BikeEntity bike;
}