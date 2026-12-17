package com.birdvision.recognition;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface DetectionResultRepository extends JpaRepository<DetectionResult, Long> {

    List<DetectionResult> findByRecognitionRecordIdOrderById(Long recognitionRecordId);

    @Query("""
            select d.recognitionRecord.id, d.speciesName
            from DetectionResult d
            where d.recognitionRecord.id in :ids
            order by d.id
            """)
    List<Object[]> findSpeciesNamesByRecordIds(@Param("ids") Collection<Long> ids);

    void deleteByRecognitionRecordId(Long recognitionRecordId);

    @Query("""
            select d.speciesName, count(d)
            from DetectionResult d
            where d.recognitionRecord.user.username = :username
              and d.recognitionRecord.status = :status
            group by d.speciesName
            order by count(d) desc, d.speciesName asc
            """)
    List<Object[]> countSpeciesForUser(
            @Param("username") String username,
            @Param("status") RecognitionRecord.Status status);

    @Query("""
            select d.speciesName, count(d)
            from DetectionResult d
            where d.recognitionRecord.status = :status
            group by d.speciesName
            order by count(d) desc, d.speciesName asc
            """)
    List<Object[]> countSpecies(@Param("status") RecognitionRecord.Status status);
}
