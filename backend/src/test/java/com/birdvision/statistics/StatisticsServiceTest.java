package com.birdvision.statistics;

import com.birdvision.recognition.DetectionResult;
import com.birdvision.recognition.DetectionResultRepository;
import com.birdvision.recognition.RecognitionRecord;
import com.birdvision.recognition.RecognitionRecordRepository;
import com.birdvision.user.User;
import com.birdvision.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class StatisticsServiceTest {

    @Autowired
    private StatisticsService statisticsService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RecognitionRecordRepository recordRepository;

    @Autowired
    private DetectionResultRepository detectionRepository;

    @Test
    void userStatisticsCountEachSuccessfulBirdAndKeepOtherUsersOut() {
        User owner = user("owner_stats");
        User other = user("other_stats");
        RecognitionRecord first = record(owner, RecognitionRecord.Status.SUCCESS, 100L,
                LocalDateTime.of(2026, 11, 1, 9, 0));
        detection(first, "白鹭");
        detection(first, "白鹭");
        detection(first, "麻雀");
        RecognitionRecord second = record(owner, RecognitionRecord.Status.SUCCESS, 300L,
                LocalDateTime.of(2026, 11, 2, 9, 0));
        detection(second, "白鹭");
        RecognitionRecord failed = record(owner, RecognitionRecord.Status.FAILED, null,
                LocalDateTime.of(2026, 11, 2, 10, 0));
        detection(failed, "乌鸦");
        RecognitionRecord foreign = record(other, RecognitionRecord.Status.SUCCESS, 200L,
                LocalDateTime.of(2026, 10, 15, 9, 0));
        detection(foreign, "麻雀");

        StatisticsService.StatisticsView daily = statisticsService.forUser("owner_stats", "day");
        assertThat(daily.totalCount()).isEqualTo(3);
        assertThat(daily.successCount()).isEqualTo(2);
        assertThat(daily.failedCount()).isEqualTo(1);
        assertThat(daily.pendingCount()).isZero();
        assertThat(daily.processingCount()).isZero();
        assertThat(daily.averageInferenceTimeMs()).isEqualTo(200.0);
        assertThat(daily.speciesCounts()).containsExactly(
                new StatisticsService.NamedCount("白鹭", 3),
                new StatisticsService.NamedCount("麻雀", 1));
        assertThat(daily.trend()).containsExactly(
                new StatisticsService.TrendPoint("2026-11-01", 1),
                new StatisticsService.TrendPoint("2026-11-02", 2));

        StatisticsService.StatisticsView monthly = statisticsService.forUser("owner_stats", "month");
        assertThat(monthly.trend()).containsExactly(new StatisticsService.TrendPoint("2026-11", 3));

        StatisticsService.StatisticsView global = statisticsService.global("month");
        assertThat(global.totalCount()).isEqualTo(4);
        assertThat(global.successCount()).isEqualTo(3);
        assertThat(global.failedCount()).isEqualTo(1);
        assertThat(global.averageInferenceTimeMs()).isEqualTo(200.0);
        assertThat(global.speciesCounts()).containsExactly(
                new StatisticsService.NamedCount("白鹭", 3),
                new StatisticsService.NamedCount("麻雀", 2));
        assertThat(global.trend()).containsExactly(
                new StatisticsService.TrendPoint("2026-10", 1),
                new StatisticsService.TrendPoint("2026-11", 3));
    }

    @Test
    void emptyUserHasZeroCountsAndNoAverage() {
        user("empty_stats");

        StatisticsService.StatisticsView statistics = statisticsService.forUser("empty_stats", "day");

        assertThat(statistics.totalCount()).isZero();
        assertThat(statistics.averageInferenceTimeMs()).isNull();
        assertThat(statistics.speciesCounts()).isEmpty();
        assertThat(statistics.trend()).isEmpty();
        assertThat(statistics.speciesCountRule()).contains("计为 2");
    }

    private User user(String username) {
        User user = new User();
        user.setUsername(username);
        user.setPasswordHash("$2a$10$abcdefghijklmnopqrstuv");
        user.setNickname(username);
        user.setRole(User.Role.USER);
        return userRepository.save(user);
    }

    private RecognitionRecord record(
            User user,
            RecognitionRecord.Status status,
            Long inferenceTimeMs,
            LocalDateTime createdAt) {
        RecognitionRecord record = new RecognitionRecord();
        record.setUser(user);
        record.setOriginalName("bird.jpg");
        record.setStoredPath("2026/11/bird.jpg");
        record.setStatus(status);
        record.setInferenceTimeMs(inferenceTimeMs);
        record.setCreatedAt(createdAt);
        return recordRepository.save(record);
    }

    private void detection(RecognitionRecord record, String speciesName) {
        DetectionResult result = new DetectionResult();
        result.setRecognitionRecord(record);
        result.setClassId(1);
        result.setSpeciesName(speciesName);
        result.setConfidence(new BigDecimal("0.900000"));
        result.setX1(BigDecimal.ONE);
        result.setY1(BigDecimal.ONE);
        result.setX2(BigDecimal.TEN);
        result.setY2(BigDecimal.TEN);
        detectionRepository.save(result);
    }
}
