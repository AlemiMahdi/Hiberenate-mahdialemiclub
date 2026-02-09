package com.mahdi.repository;

import com.mahdi.entity.Rental;
import com.mahdi.entity.RentalType;
import java.util.List;

public interface RentalRepository {
    Rental save(Rental rental);

    Rental findById(Long id);

    List<Rental> findAll();

    List<Rental> findActiveRentals();

    List<Rental> findCompletedRentals();

    List<Rental> findByMemberId(Long memberId);

    boolean isItemCurrentlyRented(RentalType type, Long objectId);

    Rental update(Rental rental);

    void delete(Long id);
}
