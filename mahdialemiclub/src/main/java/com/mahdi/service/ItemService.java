package com.mahdi.service;

import com.mahdi.entity.*;
import com.mahdi.repository.*;
import java.util.*;

public class ItemService {

    private final CameraRepository cameraRepository;
    private final DroneRepository droneRepository;
    private final GoProRepository goProRepository;

    public ItemService(CameraRepository cameraRepository,
            DroneRepository droneRepository,
            GoProRepository goProRepository) {
        this.cameraRepository = cameraRepository;
        this.droneRepository = droneRepository;
        this.goProRepository = goProRepository;
    }

    public Map<String, List<?>> getAllItems() {
        Map<String, List<?>> allItems = new HashMap<>();
        allItems.put("cameras", cameraRepository.findAll());
        allItems.put("drones", droneRepository.findAll());
        allItems.put("gopros", goProRepository.findAll());
        return allItems;
    }

    public Map<String, List<?>> getAvailableItems() {
        Map<String, List<?>> availableItems = new HashMap<>();
        availableItems.put("cameras", cameraRepository.findAvailable());
        availableItems.put("drones", droneRepository.findAvailable());
        availableItems.put("gopros", goProRepository.findAvailable());
        return availableItems;
    }

    public List<?> filterByType(RentalType type) {
        switch (type) {
            case CAMERA:
                return cameraRepository.findAll();
            case DRONE:
                return droneRepository.findAll();
            case GOPRO:
                return goProRepository.findAll();
            default:
                return new ArrayList<>();
        }
    }

    public List<?> getAvailableByType(RentalType type) {
        switch (type) {
            case CAMERA:
                return cameraRepository.findAvailable();
            case DRONE:
                return droneRepository.findAvailable();
            case GOPRO:
                return goProRepository.findAvailable();
            default:
                return new ArrayList<>();
        }
    }

}