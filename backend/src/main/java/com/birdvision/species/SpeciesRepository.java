package com.birdvision.species;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface SpeciesRepository extends JpaRepository<Species, Long>, JpaSpecificationExecutor<Species> {

    boolean existsByClassId(Integer classId);

    boolean existsByClassIdAndIdNot(Integer classId, Long id);

    Optional<Species> findByClassId(Integer classId);
}
