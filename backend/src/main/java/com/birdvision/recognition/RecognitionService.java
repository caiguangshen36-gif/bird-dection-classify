package com.birdvision.recognition;

import com.birdvision.admin.OperationLogService;
import com.birdvision.ai.AiInferenceClient;
import com.birdvision.common.BusinessException;
import com.birdvision.common.PageQuery;
import com.birdvision.common.PageResponse;
import com.birdvision.model.ClsModelService;
import com.birdvision.storage.StorageService;
import com.birdvision.user.User;
import com.birdvision.user.UserRepository;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class RecognitionService {

    private final UserRepository userRepository;
    private final RecognitionRecordRepository recordRepository;
    private final DetectionResultRepository detectionRepository;
    private final StorageService storageService;
    private final AiInferenceClient aiClient;
    private final OperationLogService operationLogService;
    private final ClsModelService clsModelService;
    private final TransactionTemplate transactionTemplate;

    public RecognitionService(
            UserRepository userRepository,
            RecognitionRecordRepository recordRepository,
            DetectionResultRepository detectionRepository,
            StorageService storageService,
            AiInferenceClient aiClient,
            OperationLogService operationLogService,
            ClsModelService clsModelService,
            PlatformTransactionManager transactionManager) {
        this.userRepository = userRepository;
        this.recordRepository = recordRepository;
        this.detectionRepository = detectionRepository;
        this.storageService = storageService;
        this.aiClient = aiClient;
        this.operationLogService = operationLogService;
        this.clsModelService = clsModelService;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    public RecognitionView recognize(String username, MultipartFile file) {
        User user = findUser(username);
        StorageService.StoredFile storedFile = storageService.storeImage(file);

        RecognitionRecord record = new RecognitionRecord();
        record.setUser(user);
        record.setOriginalName(safeOriginalName(file.getOriginalFilename()));
        record.setStoredPath(storedFile.relativePath());
        record.setFileSize(file.getSize());
        record.setStatus(RecognitionRecord.Status.PROCESSING);
        recordRepository.save(record);
        return applyPrediction(record, storedFile.absolutePath());
    }

    public RecognitionView retry(String username, Long id) {
        RecognitionRecord record = ownedRecord(username, id);
        if (record.getStatus() != RecognitionRecord.Status.FAILED) {
            throw BusinessException.badRequest("只有识别失败的记录可以重新识别");
        }
        Path imagePath = storageService.resolveStored(record.getStoredPath());
        if (!Files.isRegularFile(imagePath)) {
            throw BusinessException.badRequest("原图已不存在，无法重新识别");
        }
        transactionTemplate.executeWithoutResult(status -> {
            detectionRepository.deleteByRecognitionRecordId(record.getId());
            record.setStatus(RecognitionRecord.Status.PROCESSING);
            record.setDetectionCount(0);
            record.setInferenceTimeMs(null);
            record.setModelVersion(null);
            record.setErrorMessage(null);
            recordRepository.save(record);
        });
        return applyPrediction(record, imagePath);
    }

    @Transactional(readOnly = true)
    public PageResponse<RecognitionSummary> myRecords(
            String username,
            int page,
            int size,
            String status,
            String speciesName,
            LocalDateTime startTime,
            LocalDateTime endTime) {
        return PageResponse.from(findRecords(username, true, page, size, status, speciesName, startTime, endTime)
                .map(this::toSummary));
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminRecognitionSummary> adminRecords(
            String username,
            int page,
            int size,
            String status,
            String speciesName,
            LocalDateTime startTime,
            LocalDateTime endTime) {
        var records = findRecords(normalizeKeyword(username, 50, "用户名过长"), false,
                page, size, status, speciesName, startTime, endTime);
        Map<Long, List<String>> speciesNames = speciesNames(records.getContent());
        return PageResponse.from(records.map(record -> toAdminSummary(
                record, speciesNames.getOrDefault(record.getId(), List.of()))));
    }

    @Transactional(readOnly = true)
    public AdminRecognitionView adminRecord(Long id) {
        RecognitionRecord record = requiredRecord(id);
        return toAdminView(record, detectionRepository.findByRecognitionRecordIdOrderById(id));
    }

    @Transactional(readOnly = true)
    public ImageResource openAdminImage(Long id) {
        return openImage(null, true, id);
    }

    public void deleteByAdmin(String operatorUsername, Long id) {
        String storedPath = transactionTemplate.execute(status -> {
            RecognitionRecord record = requiredRecord(id);
            operationLogService.record(
                    operatorUsername,
                    "DELETE_RECOGNITION",
                    "RECOGNITION",
                    record.getId(),
                    "删除识别记录 " + record.getOriginalName());
            String path = record.getStoredPath();
            detectionRepository.deleteByRecognitionRecordId(record.getId());
            recordRepository.delete(record);
            return path;
        });
        storageService.deleteStored(storedPath);
    }

    private org.springframework.data.domain.Page<RecognitionRecord> findRecords(
            String userKeyword,
            boolean exactUser,
            int page,
            int size,
            String status,
            String speciesName,
            LocalDateTime startTime,
            LocalDateTime endTime) {
        PageQuery query = PageQuery.of(page, size);
        RecognitionRecord.Status parsedStatus = parseStatus(status);
        String speciesKeyword = normalizeSpecies(speciesName);
        if (startTime != null && endTime != null && startTime.isAfter(endTime)) {
            throw BusinessException.badRequest("开始时间不能晚于结束时间");
        }
        return recordRepository.findAll((root, criteriaQuery, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (userKeyword != null) {
                predicates.add(exactUser
                        ? builder.equal(root.get("user").get("username"), userKeyword)
                        : builder.like(builder.lower(root.get("user").get("username")), userKeyword, '\\'));
            }
            if (parsedStatus != null) {
                predicates.add(builder.equal(root.get("status"), parsedStatus));
            }
            if (startTime != null) {
                predicates.add(builder.greaterThanOrEqualTo(root.get("createdAt"), startTime));
            }
            if (endTime != null) {
                predicates.add(builder.lessThanOrEqualTo(root.get("createdAt"), endTime));
            }
            if (speciesKeyword != null) {
                predicates.add(speciesPredicate(root, criteriaQuery.subquery(Long.class), builder, speciesKeyword));
            }
            return predicates.isEmpty()
                    ? builder.conjunction()
                    : builder.and(predicates.toArray(Predicate[]::new));
        }, query.toPageRequest());
    }

    @Transactional(readOnly = true)
    public RecognitionView myRecord(String username, boolean admin, Long id) {
        RecognitionRecord record = visibleRecord(username, admin, id);
        return toView(record, detectionRepository.findByRecognitionRecordIdOrderById(id));
    }

    @Transactional(readOnly = true)
    public ImageResource openImage(String username, boolean admin, Long id) {
        RecognitionRecord record = visibleRecord(username, admin, id);
        StorageService.StoredImage image = storageService.loadStored(record.getStoredPath());
        return new ImageResource(image.path(), image.contentType(), record.getOriginalName());
    }

    public void delete(String username, Long id) {
        String storedPath = transactionTemplate.execute(status -> {
            RecognitionRecord record = ownedRecord(username, id);
            String path = record.getStoredPath();
            detectionRepository.deleteByRecognitionRecordId(record.getId());
            recordRepository.delete(record);
            return path;
        });
        storageService.deleteStored(storedPath);
    }

    private RecognitionView applyPrediction(RecognitionRecord record, Path imagePath) {
        try {
            AiInferenceClient.PredictionResponse prediction =
                    aiClient.predict(imagePath, clsModelService.activeKey());
            List<DetectionResult> detections = prediction.detections().stream()
                    .map(item -> toEntity(record, item))
                    .toList();
            detectionRepository.saveAll(detections);
            record.setDetectionCount(detections.size());
            record.setInferenceTimeMs(prediction.inferenceTimeMs());
            record.setModelVersion(prediction.modelVersion());
            record.setErrorMessage(null);
            record.setStatus(RecognitionRecord.Status.SUCCESS);
            recordRepository.save(record);
            return toView(record, detections);
        } catch (RuntimeException exception) {
            record.setStatus(RecognitionRecord.Status.FAILED);
            record.setDetectionCount(0);
            record.setErrorMessage(limitMessage(exception.getMessage()));
            recordRepository.save(record);
            throw exception;
        }
    }

    private Predicate speciesPredicate(
            Root<RecognitionRecord> root,
            Subquery<Long> subquery,
            jakarta.persistence.criteria.CriteriaBuilder builder,
            String speciesKeyword) {
        Root<DetectionResult> detection = subquery.from(DetectionResult.class);
        subquery.select(detection.get("id"));
        subquery.where(
                builder.equal(detection.get("recognitionRecord"), root),
                builder.like(builder.lower(detection.get("speciesName")), speciesKeyword, '\\'));
        return builder.exists(subquery);
    }

    private RecognitionRecord visibleRecord(String username, boolean admin, Long id) {
        RecognitionRecord record = recordRepository.findById(id)
                .orElseThrow(() -> BusinessException.badRequest("识别记录不存在"));
        if (!admin && !record.getUser().getUsername().equals(username)) {
            throw BusinessException.badRequest("识别记录不存在");
        }
        return record;
    }

    private RecognitionRecord ownedRecord(String username, Long id) {
        return recordRepository.findByIdAndUserUsername(id, username)
                .orElseThrow(() -> BusinessException.badRequest("识别记录不存在"));
    }

    private RecognitionRecord requiredRecord(Long id) {
        return recordRepository.findById(id)
                .orElseThrow(() -> BusinessException.badRequest("识别记录不存在"));
    }

    private Map<Long, List<String>> speciesNames(List<RecognitionRecord> records) {
        List<Long> ids = records.stream().map(RecognitionRecord::getId).toList();
        if (ids.isEmpty()) {
            return Map.of();
        }
        Map<Long, LinkedHashSet<String>> grouped = new LinkedHashMap<>();
        for (Object[] row : detectionRepository.findSpeciesNamesByRecordIds(ids)) {
            Long recordId = ((Number) row[0]).longValue();
            grouped.computeIfAbsent(recordId, key -> new LinkedHashSet<>()).add((String) row[1]);
        }
        Map<Long, List<String>> names = new LinkedHashMap<>();
        grouped.forEach((recordId, values) -> names.put(recordId, List.copyOf(values)));
        return names;
    }

    private User findUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> BusinessException.badRequest("用户不存在"));
    }

    private DetectionResult toEntity(
            RecognitionRecord record,
            AiInferenceClient.Prediction prediction) {
        if (prediction.bbox() == null) {
            throw new IllegalStateException("AI 服务返回的边界框为空");
        }
        DetectionResult result = new DetectionResult();
        result.setRecognitionRecord(record);
        result.setClassId(prediction.classId());
        result.setSpeciesName(prediction.speciesName());
        result.setConfidence(nonNull(prediction.confidence()));
        result.setDetConf(nonNull(prediction.detConf()));
        result.setClsConf(nonNull(prediction.clsConf()));
        result.setX1(nonNull(prediction.bbox().x1()));
        result.setY1(nonNull(prediction.bbox().y1()));
        result.setX2(nonNull(prediction.bbox().x2()));
        result.setY2(nonNull(prediction.bbox().y2()));
        return result;
    }

    private BigDecimal nonNull(BigDecimal value) {
        if (value == null) {
            throw new IllegalStateException("AI 服务返回了不完整的检测结果");
        }
        return value;
    }

    private AdminRecognitionSummary toAdminSummary(RecognitionRecord record, List<String> speciesNames) {
        return new AdminRecognitionSummary(
                record.getId(),
                record.getUser().getUsername(),
                record.getOriginalName(),
                adminImageUrl(record.getId()),
                record.getStatus().name(),
                record.getDetectionCount(),
                speciesNames,
                record.getInferenceTimeMs(),
                record.getCreatedAt());
    }

    private AdminRecognitionView toAdminView(RecognitionRecord record, List<DetectionResult> detections) {
        RecognitionView view = toView(record, detections);
        return new AdminRecognitionView(
                view.id(),
                record.getUser().getUsername(),
                view.originalName(),
                adminImageUrl(record.getId()),
                view.status(),
                view.errorMessage(),
                view.inferenceTimeMs(),
                view.modelVersion(),
                view.createdAt(),
                view.detections());
    }

    private RecognitionSummary toSummary(RecognitionRecord record) {
        return new RecognitionSummary(
                record.getId(),
                record.getOriginalName(),
                imageUrl(record.getId()),
                record.getStatus().name(),
                record.getDetectionCount(),
                record.getInferenceTimeMs(),
                record.getCreatedAt());
    }

    private RecognitionView toView(RecognitionRecord record, List<DetectionResult> detections) {
        List<DetectionView> views = detections.stream()
                .map(item -> new DetectionView(
                        item.getId(),
                        item.getClassId(),
                        item.getSpeciesName(),
                        item.getConfidence(),
                        item.getDetConf(),
                        item.getClsConf(),
                        item.getX1(),
                        item.getY1(),
                        item.getX2(),
                        item.getY2()))
                .toList();
        return new RecognitionView(
                record.getId(),
                record.getOriginalName(),
                imageUrl(record.getId()),
                record.getStatus().name(),
                record.getErrorMessage(),
                record.getInferenceTimeMs(),
                record.getModelVersion(),
                record.getCreatedAt(),
                views);
    }

    private String imageUrl(Long id) {
        return "/api/recognitions/" + id + "/image";
    }

    private String adminImageUrl(Long id) {
        return "/api/admin/recognitions/" + id + "/image";
    }

    private RecognitionRecord.Status parseStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        try {
            return RecognitionRecord.Status.valueOf(status.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw BusinessException.badRequest("识别状态不正确");
        }
    }

    private String normalizeSpecies(String speciesName) {
        return normalizeKeyword(speciesName, 100, "鸟种名称过长");
    }

    private String normalizeKeyword(String value, int maxLength, String tooLongMessage) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw BusinessException.badRequest(tooLongMessage);
        }
        String escaped = trimmed.toLowerCase(Locale.ROOT)
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escaped + "%";
    }

    private String safeOriginalName(String originalName) {
        if (originalName == null || originalName.isBlank()) {
            return "image";
        }
        String normalized = originalName.replace('\\', '/');
        return normalized.substring(normalized.lastIndexOf('/') + 1);
    }

    private String limitMessage(String message) {
        String value = message == null ? "识别失败" : message;
        return value.length() <= 500 ? value : value.substring(0, 500);
    }

    public record ImageResource(Path path, String contentType, String filename) {
    }

    public record AdminRecognitionSummary(
            Long id,
            String username,
            String originalName,
            String imageUrl,
            String status,
            int detectionCount,
            List<String> speciesNames,
            Long inferenceTimeMs,
            LocalDateTime createdAt) {
    }

    public record AdminRecognitionView(
            Long id,
            String username,
            String originalName,
            String imageUrl,
            String status,
            String errorMessage,
            Long inferenceTimeMs,
            String modelVersion,
            LocalDateTime createdAt,
            List<DetectionView> detections) {
    }

    public record RecognitionSummary(
            Long id,
            String originalName,
            String imageUrl,
            String status,
            int detectionCount,
            Long inferenceTimeMs,
            LocalDateTime createdAt) {
    }

    public record RecognitionView(
            Long id,
            String originalName,
            String imageUrl,
            String status,
            String errorMessage,
            Long inferenceTimeMs,
            String modelVersion,
            LocalDateTime createdAt,
            List<DetectionView> detections) {
    }

    public record DetectionView(
            Long id,
            Integer classId,
            String speciesName,
            BigDecimal confidence,
            BigDecimal detConf,
            BigDecimal clsConf,
            BigDecimal x1,
            BigDecimal y1,
            BigDecimal x2,
            BigDecimal y2) {
    }
}
