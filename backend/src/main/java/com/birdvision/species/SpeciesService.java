package com.birdvision.species;

import com.birdvision.ai.AiInferenceClient;
import com.birdvision.common.BusinessException;
import com.birdvision.common.PageQuery;
import com.birdvision.common.PageResponse;
import com.birdvision.model.ClsModelService;
import com.birdvision.storage.StorageService;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class SpeciesService {

    private final SpeciesRepository speciesRepository;
    private final StorageService storageService;
    private final AiInferenceClient aiClient;
    private final ClsModelService clsModelService;

    public SpeciesService(
            SpeciesRepository speciesRepository,
            StorageService storageService,
            AiInferenceClient aiClient,
            ClsModelService clsModelService) {
        this.speciesRepository = speciesRepository;
        this.storageService = storageService;
        this.aiClient = aiClient;
        this.clsModelService = clsModelService;
    }

    @Transactional(readOnly = true)
    public PageResponse<SpeciesView> listPublic(String keyword, int page, int size) {
        return list(keyword, true, page, size, false);
    }

    @Transactional(readOnly = true)
    public SpeciesView getPublic(Long id) {
        Species species = findEnabled(id);
        return toView(species, false);
    }

    @Transactional(readOnly = true)
    public ImageResource openPublicImage(Long id) {
        return openImage(findEnabled(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<SpeciesView> listAdmin(String keyword, Boolean enabled, int page, int size) {
        return list(keyword, enabled, page, size, true);
    }

    @Transactional(readOnly = true)
    public SpeciesView getAdmin(Long id) {
        return toView(find(id), true);
    }

    @Transactional
    public SpeciesView create(SpeciesCommand command) {
        if (speciesRepository.existsByClassId(command.classId())) {
            throw BusinessException.badRequest("类别编号已存在");
        }
        Species species = new Species();
        apply(species, command);
        return toView(speciesRepository.save(species), true);
    }

    @Transactional
    public SpeciesView update(Long id, SpeciesCommand command) {
        Species species = find(id);
        if (speciesRepository.existsByClassIdAndIdNot(command.classId(), id)) {
            throw BusinessException.badRequest("类别编号已存在");
        }
        apply(species, command);
        return toView(speciesRepository.save(species), true);
    }

    @Transactional
    public SpeciesView updateStatus(Long id, boolean enabled) {
        Species species = find(id);
        species.setEnabled(enabled);
        return toView(speciesRepository.save(species), true);
    }

    @Transactional
    public String delete(Long id) {
        Species species = find(id);
        String image = species.getExampleImage();
        String name = species.getChineseName();
        speciesRepository.delete(species);
        if (image != null && !image.isBlank()) {
            storageService.deleteStored(image);
        }
        return name;
    }

    @Transactional
    public int clearAll() {
        List<Species> all = speciesRepository.findAll();
        for (Species species : all) {
            String image = species.getExampleImage();
            if (image != null && !image.isBlank()) {
                storageService.deleteStored(image);
            }
        }
        speciesRepository.deleteAll();
        return all.size();
    }

    public SpeciesView uploadImage(Long id, MultipartFile file) {
        Species species = find(id);
        StorageService.StoredFile stored = storageService.storeSpeciesImage(file);
        String previous = species.getExampleImage();
        species.setExampleImage(stored.relativePath());
        speciesRepository.saveAndFlush(species);
        if (previous != null && !previous.equals(stored.relativePath())) {
            storageService.deleteStored(previous);
        }
        return toView(species, true);
    }

    @Transactional(readOnly = true)
    public ImageResource openAdminImage(Long id) {
        return openImage(find(id));
    }

    @Transactional
    public ImportResult importModelClasses() {
        AiInferenceClient.ModelInfo model = aiClient.modelInfo();
        Map<Integer, AiInferenceClient.ModelClass> classes = validateClasses(model);
        int created = 0;
        int skipped = 0;
        for (Map.Entry<Integer, AiInferenceClient.ModelClass> entry : classes.entrySet()) {
            if (speciesRepository.existsByClassId(entry.getKey())) {
                skipped++;
                continue;
            }
            AiInferenceClient.ModelClass item = entry.getValue();
            Species species = new Species();
            species.setClassId(entry.getKey());
            species.setChineseName(item.speciesName());
            species.setEnglishName(item.englishName());
            species.setScientificName(item.scientificName());
            species.setDescription(item.description());
            speciesRepository.save(species);
            created++;
        }
        return new ImportResult(activeModelVersion(model), created, skipped);
    }

    @Transactional(readOnly = true)
    public ConsistencyReport checkConsistency() {
        AiInferenceClient.ModelInfo model = aiClient.modelInfo();
        Map<Integer, AiInferenceClient.ModelClass> classes = validateClasses(model);
        Map<Integer, Species> stored = new LinkedHashMap<>();
        for (Species species : speciesRepository.findAll()) {
            stored.put(species.getClassId(), species);
        }

        List<MatchedClass> matched = new ArrayList<>();
        List<ModelClassItem> missing = new ArrayList<>();
        List<NameMismatch> mismatches = new ArrayList<>();
        for (Map.Entry<Integer, AiInferenceClient.ModelClass> entry : classes.entrySet()) {
            Species species = stored.remove(entry.getKey());
            String modelName = entry.getValue().speciesName();
            if (species == null) {
                missing.add(new ModelClassItem(entry.getKey(), modelName));
            } else if (!species.getChineseName().equals(modelName)) {
                mismatches.add(new NameMismatch(
                        species.getId(), entry.getKey(), modelName, species.getChineseName()));
            } else {
                matched.add(new MatchedClass(species.getId(), entry.getKey(), species.getChineseName()));
            }
        }
        List<StoredClass> extra = stored.values().stream()
                .map(species -> new StoredClass(species.getId(), species.getClassId(), species.getChineseName()))
                .toList();
        return new ConsistencyReport(
                activeModelVersion(model),
                missing.isEmpty() && mismatches.isEmpty() && extra.isEmpty(),
                matched,
                missing,
                mismatches,
                extra);
    }

    private PageResponse<SpeciesView> list(
            String keyword,
            Boolean enabled,
            int page,
            int size,
            boolean admin) {
        PageQuery query = PageQuery.of(page, size);
        return PageResponse.from(speciesRepository.findAll(
                        search(normalizeKeyword(keyword), enabled),
                        query.toPageRequest(Sort.by(Sort.Direction.ASC, "classId")))
                .map(species -> toView(species, admin)));
    }

    private Specification<Species> search(String keyword, Boolean enabled) {
        return (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (enabled != null) {
                predicates.add(builder.equal(root.get("enabled"), enabled));
            }
            if (keyword != null) {
                predicates.add(builder.or(
                        builder.like(builder.lower(root.get("chineseName")), keyword, '\\'),
                        builder.like(builder.lower(root.get("englishName")), keyword, '\\'),
                        builder.like(builder.lower(root.get("scientificName")), keyword, '\\')));
            }
            return predicates.isEmpty()
                    ? builder.conjunction()
                    : builder.and(predicates.toArray(Predicate[]::new));
        };
    }

    private Map<Integer, AiInferenceClient.ModelClass> validateClasses(AiInferenceClient.ModelInfo model) {
        Map<Integer, AiInferenceClient.ModelClass> classes = new LinkedHashMap<>();
        for (AiInferenceClient.ModelClass item : model.classes()) {
            if (item.classId() == null || item.classId() < 0
                    || item.speciesName() == null || item.speciesName().isBlank()) {
                throw BusinessException.badRequest("模型类别缺少编号或名称");
            }
            String name = item.speciesName().trim();
            if (name.length() > 100) {
                throw BusinessException.badRequest("模型类别名称过长");
            }
            AiInferenceClient.ModelClass normalized = new AiInferenceClient.ModelClass(
                    item.classId(),
                    name,
                    blankToNull(item.englishName()),
                    blankToNull(item.scientificName()),
                    blankToNull(item.description()));
            if (classes.putIfAbsent(item.classId(), normalized) != null) {
                throw BusinessException.badRequest("模型类别编号重复");
            }
        }
        return classes;
    }

    /**
     * 一致性检查 / 导入结果里展示的「模型」应使用当前激活分类模型的版本号，
     * 与识别记录中的 modelVersion 一致；AI 服务 /model-info 的兜底版本串作为回退。
     */
    private String activeModelVersion(AiInferenceClient.ModelInfo model) {
        String version = aiClient.clsVersion(clsModelService.activeKey());
        return (version == null || version.isBlank()) ? model.modelVersion() : version;
    }

    private void apply(Species species, SpeciesCommand command) {
        species.setClassId(command.classId());
        species.setChineseName(command.chineseName().trim());
        species.setEnglishName(blankToNull(command.englishName()));
        species.setScientificName(blankToNull(command.scientificName()));
        species.setDescription(blankToNull(command.description()));
        species.setDistribution(blankToNull(command.distribution()));
    }

    private Species findEnabled(Long id) {
        Species species = find(id);
        if (!species.isEnabled()) {
            throw BusinessException.badRequest("鸟种不存在");
        }
        return species;
    }

    private Species find(Long id) {
        return speciesRepository.findById(id)
                .orElseThrow(() -> BusinessException.badRequest("鸟种不存在"));
    }

    private ImageResource openImage(Species species) {
        if (species.getExampleImage() == null || species.getExampleImage().isBlank()) {
            throw BusinessException.badRequest("示例图片不存在");
        }
        StorageService.StoredImage image = storageService.loadStored(species.getExampleImage());
        return new ImageResource(image.path(), image.contentType(), species.getChineseName());
    }

    private SpeciesView toView(Species species, boolean admin) {
        String imageUrl = null;
        if (species.getExampleImage() != null && !species.getExampleImage().isBlank()) {
            imageUrl = admin
                    ? "/api/admin/species/" + species.getId() + "/image"
                    : "/api/species/" + species.getId() + "/image";
        }
        return new SpeciesView(
                species.getId(),
                species.getClassId(),
                species.getChineseName(),
                species.getEnglishName(),
                species.getScientificName(),
                species.getDescription(),
                species.getDistribution(),
                imageUrl,
                species.isEnabled(),
                species.getUpdatedAt());
    }

    private String normalizeKeyword(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return null;
        }
        String trimmed = keyword.trim();
        if (trimmed.length() > 100) {
            throw BusinessException.badRequest("搜索关键词过长");
        }
        String escaped = trimmed.toLowerCase(Locale.ROOT)
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escaped + "%";
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    public record SpeciesCommand(
            Integer classId,
            String chineseName,
            String englishName,
            String scientificName,
            String description,
            String distribution) {
    }

    public record SpeciesView(
            Long id,
            Integer classId,
            String chineseName,
            String englishName,
            String scientificName,
            String description,
            String distribution,
            String imageUrl,
            boolean enabled,
            LocalDateTime updatedAt) {
    }

    public record ImageResource(java.nio.file.Path path, String contentType, String filename) {
    }

    public record ImportResult(String modelVersion, int created, int skipped) {
    }

    public record ConsistencyReport(
            String modelVersion,
            boolean consistent,
            List<MatchedClass> matched,
            List<ModelClassItem> missingInDatabase,
            List<NameMismatch> nameMismatches,
            List<StoredClass> extraInDatabase) {
    }

    public record MatchedClass(Long id, Integer classId, String chineseName) {
    }

    public record ModelClassItem(Integer classId, String speciesName) {
    }

    public record NameMismatch(Long id, Integer classId, String modelName, String chineseName) {
    }

    public record StoredClass(Long id, Integer classId, String chineseName) {
    }
}
