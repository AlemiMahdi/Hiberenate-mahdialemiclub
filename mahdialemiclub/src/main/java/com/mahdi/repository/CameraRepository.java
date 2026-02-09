package com.mahdi.repository;

import com.mahdi.entity.Camera;
import java.util.List;

public interface CameraRepository {
    Camera findById(Long id);

    List<Camera> findAll();

    List<Camera> findAvailable();

    Camera update(Camera camera);
}