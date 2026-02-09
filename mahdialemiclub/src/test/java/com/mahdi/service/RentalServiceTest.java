package com.mahdi.service;

import com.mahdi.entity.*;
import com.mahdi.repository.*;
import com.mahdi.exceptions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("RentalService Enhetstester")
class RentalServiceTest {

    @Mock
    private RentalRepository rentalRepository;
    @Mock
    private MemberRepository memberRepository;
    @Mock
    private CameraRepository cameraRepository;
    @Mock
    private DroneRepository droneRepository;
    @Mock
    private GoProRepository goProRepository;

    private RentalService rentalService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        rentalService = new RentalService(
                rentalRepository, memberRepository,
                cameraRepository, droneRepository, goProRepository);
    }

    @Test
    @DisplayName("Test 4: Skapa rental - ska kasta exception när medlem inte finns")
    void testCreateRental_WhenMemberNotFound_ShouldThrowException() {

        Long memberId = 999L;
        when(memberRepository.findById(memberId)).thenReturn(null);

        assertThrows(MemberNotFoundException.class, () -> {
            rentalService.createRental(
                    memberId, RentalType.CAMERA, 1L,
                    LocalDate.now(), LocalDate.now().plusDays(7));
        });

        verify(memberRepository, times(1)).findById(memberId);
        verify(rentalRepository, never()).save(any(Rental.class));
    }

    @Test
    @DisplayName("Test 5: Skapa rental - ska kasta exception när item redan är uthyrd")
    void testCreateRental_WhenItemNotAvailable_ShouldThrowException() {

        Long memberId = 1L;
        Long cameraId = 1L;

        Member member = new Member("Alice", Member.MemberLevel.STANDARD);

        Camera camera = new Camera("Canon EOS", "Full Frame", "RF 24-70mm", 500.0);

        camera.setAvailable(false);

        when(memberRepository.findById(memberId)).thenReturn(member);
        when(cameraRepository.findById(cameraId)).thenReturn(camera);

        assertThrows(ItemAlreadyRentedException.class, () -> {
            rentalService.createRental(
                    memberId, RentalType.CAMERA, cameraId,
                    LocalDate.now(), LocalDate.now().plusDays(7));
        });

        verify(rentalRepository, never()).save(any(Rental.class));
    }

    @Test
    @DisplayName("Test 6: Skapa rental - ska kasta exception vid ogiltiga datum")
    void testCreateRental_WhenEndDateBeforeStartDate_ShouldThrowException() {

        Long memberId = 1L;
        Member member = new Member("Alice", Member.MemberLevel.STANDARD);

        when(memberRepository.findById(memberId)).thenReturn(member);

        LocalDate startDate = LocalDate.now();
        LocalDate endDate = LocalDate.now().minusDays(1);

        assertThrows(InvalidDateException.class, () -> {
            rentalService.createRental(memberId, RentalType.CAMERA, 1L, startDate, endDate);
        });
    }
}