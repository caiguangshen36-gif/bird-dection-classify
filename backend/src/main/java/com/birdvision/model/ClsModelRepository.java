package com.birdvision.model;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClsModelRepository extends JpaRepository<ClsModel, Long> {

    Optional<ClsModel> findByModelKey(String modelKey);

    Optional<ClsModel> findByActiveTrue();

    List<ClsModel> findAllByOrderByIdAsc();
}
