package com.birdvision.model;

import com.birdvision.ai.AiInferenceClient;
import com.birdvision.common.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 分类模型目录 + 当前激活模型的读取与切换。
 *
 * <p>激活状态持久化在数据库，识别时读取 {@link #activeKey()} 传给 AI 服务；切换只影响
 * 之后的新识别，历史识别记录各自保留 model_version。</p>
 */
@Service
public class ClsModelService {

    /** 无任何激活记录（如测试环境的空表）时的兜底 key，与 ai-service 默认一致。 */
    public static final String DEFAULT_MODEL_KEY = "v1";

    private final ClsModelRepository repository;
    private final AiInferenceClient aiClient;

    public ClsModelService(ClsModelRepository repository, AiInferenceClient aiClient) {
        this.repository = repository;
        this.aiClient = aiClient;
    }

    public ModelOverview overview() {
        List<ClsModel> models = repository.findAllByOrderByIdAsc();
        Map<String, Boolean> loaded = aiClient.clsModelsLoaded();
        String currentKey = models.stream()
                .filter(ClsModel::isActive)
                .map(ClsModel::getModelKey)
                .findFirst()
                .orElse(DEFAULT_MODEL_KEY);
        List<ModelView> views = models.stream()
                .map(model -> toView(model, loaded.get(model.getModelKey())))
                .toList();
        return new ModelOverview(currentKey, views);
    }

    @Transactional(readOnly = true)
    public String activeKey() {
        return repository.findByActiveTrue()
                .map(ClsModel::getModelKey)
                .orElse(DEFAULT_MODEL_KEY);
    }

    @Transactional
    public void activate(String key) {
        if (repository.findByModelKey(key).isEmpty()) {
            throw BusinessException.badRequest("分类模型不存在");
        }
        // 切换前校验目标模型已加载（B-03）：未加载/未知（AI 不可用）一律拒绝，避免切过去后所有识别失败。
        Boolean loaded = aiClient.clsModelsLoaded().get(key);
        if (!Boolean.TRUE.equals(loaded)) {
            throw BusinessException.badRequest("目标分类模型未加载，无法切换");
        }
        // 原子切换：先全部置非激活，再激活目标（配合 cls_model.active_flag 唯一约束保证最多一行激活）。
        repository.deactivateAll();
        repository.activateOne(key);
    }

    private ModelView toView(ClsModel model, Boolean loaded) {
        return new ModelView(
                model.getId(),
                model.getModelKey(),
                model.getModelName(),
                model.getDescription(),
                model.getImgsz(),
                model.getExpandRatio(),
                model.isActive(),
                loaded,
                model.getUpdatedAt());
    }

    public record ModelOverview(String currentKey, List<ModelView> models) {
    }

    public record ModelView(
            Long id,
            String key,
            String name,
            String description,
            Integer imgsz,
            BigDecimal expandRatio,
            boolean active,
            Boolean loaded,
            java.time.LocalDateTime updatedAt) {
    }
}
