package com.mahdi.repository;

import com.mahdi.entity.Drone;
import java.util.List;

public interface DroneRepository {
    Drone findById(Long id);

    List<Drone> findAll();

    List<Drone> findAvailable();

    Drone update(Drone drone);
}
