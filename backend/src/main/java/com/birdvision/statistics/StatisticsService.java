package com.birdvision.statistics;

import com.birdvision.common.BusinessException;
import com.birdvision.recognition.DetectionResultRepository;
import com.birdvision.recognition.RecognitionRecord;
import com.birdvision.recognition.RecognitionRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class StatisticsService {

    static final String SPECIES_COUNT_RULE = "按检测框计数：同一张图片中的两只同种鸟计为 2，只统计识别成功的结果。";

    private final RecognitionRecordRepository recordRepository;
    private final DetectionResultRepository detectionRepository;

    public StatisticsService(
            RecognitionRecordRepository recordRepository,
            DetectionResultRepository detectionRepository) {
        this.recordRepository = recordRepository;
        this.detectionRepository = detectionRepository;
    }

    @Transactional(readOnly = true)
    public StatisticsView forUser(String username, String granularity) {
        Granularity period = parseGranularity(granularity);
        return build(
                recordRepository.countByStatusForUser(username),
                recordRepository.averageInferenceForUser(username),
                detectionRepository.countSpeciesForUser(username, RecognitionRecord.Status.SUCCESS),
                period == Granularity.MONTH
                        ? recordRepository.monthlyTrendForUser(username)
                        : recordRepository.dailyTrendForUser(username),
                period);
    }

    @Transactional(readOnly = true)
    public StatisticsView global(String granularity) {
        Granularity period = parseGranularity(granularity);
        return build(
                recordRepository.countByStatus(),
                recordRepository.averageInference(),
                detectionRepository.countSpecies(RecognitionRecord.Status.SUCCESS),
                period == Granularity.MONTH
                        ? recordRepository.monthlyTrend()
                        : recordRepository.dailyTrend(),
                period);
    }

    private StatisticsView build(
            List<Object[]> statusRows,
            Double averageInference,
            List<Object[]> speciesRows,
            List<Object[]> trendRows,
            Granularity granularity) {
        Map<RecognitionRecord.Status, Long> counts = new EnumMap<>(RecognitionRecord.Status.class);
        for (Object[] row : statusRows) {
            counts.put((RecognitionRecord.Status) row[0], longValue(row[1]));
        }
        long success = count(counts, RecognitionRecord.Status.SUCCESS);
        long failed = count(counts, RecognitionRecord.Status.FAILED);
        long pending = count(counts, RecognitionRecord.Status.PENDING);
        long processing = count(counts, RecognitionRecord.Status.PROCESSING);
        return new StatisticsView(
                success + failed + pending + processing,
                success,
                failed,
                pending,
                processing,
                roundAverage(averageInference),
                SPECIES_COUNT_RULE,
                speciesCounts(speciesRows),
                granularity.name().toLowerCase(Locale.ROOT),
                trend(trendRows, granularity));
    }

    private List<NamedCount> speciesCounts(List<Object[]> rows) {
        List<NamedCount> counts = new ArrayList<>();
        for (Object[] row : rows) {
            counts.add(new NamedCount((String) row[0], longValue(row[1])));
        }
        return counts;
    }

    private List<TrendPoint> trend(List<Object[]> rows, Granularity granularity) {
        List<TrendPoint> points = new ArrayList<>();
        for (Object[] row : rows) {
            int year = intValue(row[0]);
            int month = intValue(row[1]);
            if (granularity == Granularity.MONTH) {
                points.add(new TrendPoint(String.format("%04d-%02d", year, month), longValue(row[2])));
            } else {
                points.add(new TrendPoint(
                        String.format("%04d-%02d-%02d", year, month, intValue(row[2])),
                        longValue(row[3])));
            }
        }
        return points;
    }

    private Granularity parseGranularity(String granularity) {
        if (granularity == null || granularity.isBlank() || "day".equalsIgnoreCase(granularity)) {
            return Granularity.DAY;
        }
        if ("month".equalsIgnoreCase(granularity)) {
            return Granularity.MONTH;
        }
        throw BusinessException.badRequest("统计粒度只能是 day 或 month");
    }

    private long count(Map<RecognitionRecord.Status, Long> counts, RecognitionRecord.Status status) {
        return counts.getOrDefault(status, 0L);
    }

    private Double roundAverage(Double value) {
        if (value == null) {
            return null;
        }
        return Math.round(value * 10.0) / 10.0;
    }

    private int intValue(Object value) {
        return ((Number) value).intValue();
    }

    private long longValue(Object value) {
        return ((Number) value).longValue();
    }

    private enum Granularity {
        DAY, MONTH
    }

    public record StatisticsView(
            long totalCount,
            long successCount,
            long failedCount,
            long pendingCount,
            long processingCount,
            Double averageInferenceTimeMs,
            String speciesCountRule,
            List<NamedCount> speciesCounts,
            String trendGranularity,
            List<TrendPoint> trend) {
    }

    public record NamedCount(String name, long count) {
    }

    public record TrendPoint(String period, long count) {
    }
}
