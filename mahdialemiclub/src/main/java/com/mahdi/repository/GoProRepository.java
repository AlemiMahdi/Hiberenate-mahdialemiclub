package com.mahdi.repository;

import com.mahdi.entity.GoPro;
import java.util.List;

public interface GoProRepository {
    GoPro findById(Long id);

    List<GoPro> findAll();

    List<GoPro> findAvailable();

    GoPro update(GoPro goPro);
}
