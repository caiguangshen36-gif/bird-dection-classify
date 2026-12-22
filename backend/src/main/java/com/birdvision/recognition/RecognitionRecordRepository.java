package com.birdvision.recognition;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RecognitionRecordRepository
        extends JpaRepository<RecognitionRecord, Long>, JpaSpecificationExecutor<RecognitionRecord> {

    Optional<RecognitionRecord> findByIdAndUserUsername(Long id, String username);

    List<RecognitionRecord> findByStatus(RecognitionRecord.Status status);

    @Query("""
            select r.status, count(r)
            from RecognitionRecord r
            where r.user.username = :username
            group by r.status
            """)
    List<Object[]> countByStatusForUser(@Param("username") String username);

    @Query("""
            select r.status, count(r)
            from RecognitionRecord r
            group by r.status
            """)
    List<Object[]> countByStatus();

    @Query("""
            select avg(r.inferenceTimeMs)
            from RecognitionRecord r
            where r.user.username = :username
              and r.inferenceTimeMs is not null
            """)
    Double averageInferenceForUser(@Param("username") String username);

    @Query("""
            select avg(r.inferenceTimeMs)
            from RecognitionRecord r
            where r.inferenceTimeMs is not null
            """)
    Double averageInference();

    @Query("""
            select year(r.createdAt), month(r.createdAt), day(r.createdAt), count(r)
            from RecognitionRecord r
            where r.user.username = :username
            group by year(r.createdAt), month(r.createdAt), day(r.createdAt)
            order by year(r.createdAt), month(r.createdAt), day(r.createdAt)
            """)
    List<Object[]> dailyTrendForUser(@Param("username") String username);

    @Query("""
            select year(r.createdAt), month(r.createdAt), day(r.createdAt), count(r)
            from RecognitionRecord r
            group by year(r.createdAt), month(r.createdAt), day(r.createdAt)
            order by year(r.createdAt), month(r.createdAt), day(r.createdAt)
            """)
    List<Object[]> dailyTrend();

    @Query("""
            select year(r.createdAt), month(r.createdAt), count(r)
            from RecognitionRecord r
            where r.user.username = :username
            group by year(r.createdAt), month(r.createdAt)
            order by year(r.createdAt), month(r.createdAt)
            """)
    List<Object[]> monthlyTrendForUser(@Param("username") String username);

    @Query("""
            select year(r.createdAt), month(r.createdAt), count(r)
            from RecognitionRecord r
            group by year(r.createdAt), month(r.createdAt)
            order by year(r.createdAt), month(r.createdAt)
            """)
    List<Object[]> monthlyTrend();
}
