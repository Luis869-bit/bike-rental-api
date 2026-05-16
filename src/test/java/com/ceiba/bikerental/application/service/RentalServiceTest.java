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

import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RentalServiceTest {

    @Mock
    private BikeJpaRepository bikeRepository;

    @Mock
    private RentalJpaRepository rentalRepository;

    @InjectMocks
    private RentalService rentalService;

    @Test
    void shouldFailIfBikeNotAvailable() {

        BikeEntity bike = BikeEntity.builder()
                .code("BIC-001")
                .type(BikeType.URBANA)
                .status(BikeStatus.ALQUILADA)
                .build();

        when(bikeRepository.findById("BIC-001"))
                .thenReturn(Optional.of(bike));

        CreateRentalRequest request = new CreateRentalRequest();

        request.setBikeCode("BIC-001");
        request.setCustomerName("Luis");
        request.setEstimatedHours(2);

        assertThrows(
                BusinessException.class,
                () -> rentalService.startRental(request)
        );
    }

    @Test
    void shouldStartRentalSuccessfully() {

        BikeEntity bike = BikeEntity.builder()
                .code("BIC-002")
                .type(BikeType.URBANA)
                .status(BikeStatus.DISPONIBLE)
                .build();

        when(bikeRepository.findById("BIC-002"))
                .thenReturn(Optional.of(bike));

        when(rentalRepository.save(any()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CreateRentalRequest request = new CreateRentalRequest();

        request.setBikeCode("BIC-002");
        request.setCustomerName("Luis");
        request.setEstimatedHours(3);

        RentalEntity rental = rentalService.startRental(request);

        assertNotNull(rental);

        assertEquals(BikeStatus.ALQUILADA, bike.getStatus());

        verify(rentalRepository, times(1)).save(any());
    }

    @Test
    void shouldCalculateCostWithoutFine() {

        BikeEntity bike = BikeEntity.builder()
                .code("BIC-003")
                .type(BikeType.URBANA)
                .status(BikeStatus.ALQUILADA)
                .build();

        RentalEntity rental = RentalEntity.builder()
                .id(1L)
                .customerName("Luis")
                .bike(bike)
                .estimatedHours(2)
                .startTime(LocalDateTime.now().minusHours(2))
                .fined(false)
                .build();

        when(rentalRepository.findByIdAndEndTimeIsNull(1L))
                .thenReturn(Optional.of(rental));

        RentalResponse response = rentalService.finishRental(1L);

        assertFalse(response.isFined());

        assertEquals(7000, response.getTotalCost());

        assertEquals(BikeStatus.DISPONIBLE, bike.getStatus());
    }

    @Test
    void shouldApplyFineWhenRentalIsDelayed() {

        BikeEntity bike = BikeEntity.builder()
                .code("BIC-002")
                .type(BikeType.URBANA)
                .status(BikeStatus.ALQUILADA)
                .build();

        RentalEntity rental = RentalEntity.builder()
                .id(1L)
                .customerName("Luis")
                .bike(bike)

                // 5 horas atrás
                .startTime(LocalDateTime.now().minusHours(5))

                // solo estimó 1 hora
                .estimatedHours(1)

                .fined(false)
                .build();

        when(rentalRepository.findByIdAndEndTimeIsNull(1L))
                .thenReturn(Optional.of(rental));

        RentalResponse response = rentalService.finishRental(1L);

        assertTrue(response.isFined());

        assertTrue(response.getRealHours() > 1);

        assertTrue(response.getTotalCost() > 0);

        verify(bikeRepository).save(any(BikeEntity.class));

        verify(rentalRepository).save(any(RentalEntity.class));
    }
}