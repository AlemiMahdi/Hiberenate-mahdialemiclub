package com.mahdi.service;

import com.mahdi.entity.*;
import com.mahdi.entity.RentalType;
import com.mahdi.repository.*;
import com.mahdi.exceptions.*;
import com.mahdi.membership.*;
import static com.mahdi.entity.Member.MemberLevel.*;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class RentalService {

    private final RentalRepository rentalRepository;
    private final MemberRepository memberRepository;
    private final CameraRepository cameraRepository;
    private final DroneRepository droneRepository;
    private final GoProRepository goProRepository;

    private Map<Member.MemberLevel, PricePolicy> pricePolicies;

    public RentalService(RentalRepository rentalRepository, MemberRepository memberRepository,
            CameraRepository cameraRepository,
            DroneRepository droneRepository, GoProRepository goProRepository) {
        this.rentalRepository = rentalRepository;
        this.memberRepository = memberRepository;
        this.cameraRepository = cameraRepository;
        this.droneRepository = droneRepository;
        this.goProRepository = goProRepository;
        this.pricePolicies = new HashMap<>();
        initializePricePolicies();
    }

    private void initializePricePolicies() {
        pricePolicies.put(STANDARD, new StandardPrice());
        pricePolicies.put(STUDENT, new StudentPrice());
        pricePolicies.put(PREMIUM, new PremiumPrice());
    }

    public Rental createRental(Long memberId, RentalType type, Long itemId,
            LocalDate startDate, LocalDate endDate) {

        Member member = memberRepository.findById(memberId);
        if (member == null) {
            throw new MemberNotFoundException("Medlem med ID " + memberId + " finns ej");
        }

        if (endDate.isBefore(startDate)) {
            throw new InvalidDateException("Slutdatum kan inte vara innan startdatum");
        }

        validateAndMarkItemAsRented(type, itemId);

        Rental rental = new Rental(member, type, itemId, startDate, endDate);

        return rentalRepository.save(rental);
    }

    private void validateAndMarkItemAsRented(RentalType type, Long itemId) {
        switch (type) {
            case CAMERA:
                Camera camera = cameraRepository.findById(itemId);
                if (camera == null) {
                    throw new ItemNotFoundException("Camera med ID " + itemId + " finns ej");
                }
                if (!camera.isAvailable()) {
                    throw new ItemAlreadyRentedException("Varan är ej tillgänglig för uthyr");
                }
                camera.setAvailable(false);
                cameraRepository.update(camera);
                break;

            case DRONE:
                Drone drone = droneRepository.findById(itemId);
                if (drone == null) {
                    throw new ItemNotFoundException("Drone med ID " + itemId + " finns ej");
                }
                if (!drone.isAvailable()) {
                    throw new ItemAlreadyRentedException("Varan är ej tillgänglig för uthyr");
                }
                drone.setAvailable(false);
                droneRepository.update(drone);
                break;

            case GOPRO:
                GoPro goPro = goProRepository.findById(itemId);
                if (goPro == null) {
                    throw new ItemNotFoundException("GoPro med ID " + itemId + " finns ej");
                }
                if (!goPro.isAvailable()) {
                    throw new ItemAlreadyRentedException("Varan är ej tillgänglig för uthyr");
                }
                goPro.setAvailable(false);
                goProRepository.update(goPro);
                break;

            default:
                throw new IllegalStateException("Okänd rental type");
        }
    }

    public double completeRental(Long rentalId, LocalDate returnDate) {

        Rental rental = rentalRepository.findById(rentalId);
        if (rental == null) {
            throw new ItemNotFoundException("Rental not found");
        }

        if (!rental.isActive()) {
            throw new IllegalStateException("Rental is already completed");
        }

        if (returnDate.isBefore(rental.getStartDate())) {
            throw new InvalidDateException("Return date cannot be before start date");
        }

        int days = (int) ChronoUnit.DAYS.between(rental.getStartDate(), returnDate) + 1;
        if (days < 1)
            days = 1;

        double basePrice = getBasePriceForRental(rental);

        PricePolicy policy = pricePolicies.get(rental.getMember().getLevel());
        double totalCost = policy.calculatePrice(basePrice, days);

        rental.setActualReturnDate(returnDate);
        rental.setTotalCost(totalCost);
        rentalRepository.update(rental);

        markItemAsAvailable(rental);

        return totalCost;
    }

    private double getBasePriceForRental(Rental rental) {
        switch (rental.getRentalType()) {
            case CAMERA:
                Camera camera = cameraRepository.findById(rental.getRentalObjectId());
                return camera.getBasePricePerDay();
            case DRONE:
                Drone drone = droneRepository.findById(rental.getRentalObjectId());
                return drone.getBasePricePerDay();
            case GOPRO:
                GoPro goPro = goProRepository.findById(rental.getRentalObjectId());
                return goPro.getBasePricePerDay();
            default:
                throw new IllegalStateException("Unknown rental type");
        }
    }

    private void markItemAsAvailable(Rental rental) {
        switch (rental.getRentalType()) {
            case CAMERA:
                Camera camera = cameraRepository.findById(rental.getRentalObjectId());
                camera.setAvailable(true);
                cameraRepository.update(camera);
                break;
            case DRONE:
                Drone drone = droneRepository.findById(rental.getRentalObjectId());
                drone.setAvailable(true);
                droneRepository.update(drone);
                break;
            case GOPRO:
                GoPro goPro = goProRepository.findById(rental.getRentalObjectId());
                goPro.setAvailable(true);
                goProRepository.update(goPro);
                break;
        }
    }

    public List<Rental> getActiveRentals() {
        return rentalRepository.findActiveRentals();
    }

    public List<Rental> getCompletedRentals() {
        return rentalRepository.findCompletedRentals();
    }

    public double calculateTotalRevenue() {
        return rentalRepository.findCompletedRentals().stream()
                .mapToDouble(Rental::getTotalCost)
                .sum();
    }

    public void setPricePolicy(Member.MemberLevel level, PricePolicy policy) {
        pricePolicies.put(level, policy);
    }
}
