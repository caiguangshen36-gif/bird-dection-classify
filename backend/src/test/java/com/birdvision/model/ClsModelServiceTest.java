package com.birdvision.model;

import com.birdvision.ai.AiInferenceClient;
import com.birdvision.common.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ClsModelServiceTest {

    @Autowired
    private ClsModelService clsModelService;

    @Autowired
    private ClsModelRepository repository;

    @MockBean
    private AiInferenceClient aiClient;

    @BeforeEach
    void stubLoadedModels() {
        when(aiClient.clsModelsLoaded()).thenReturn(Map.of("v1", true, "v2", true));
    }

    @Test
    void defaultsToV1WhenNoModelIsActive() {
        model("v1", false);

        assertThat(clsModelService.activeKey()).isEqualTo("v1");
    }

    @Test
    void activateSwitchesActiveModelAndKeepsExactlyOneActive() {
        model("v1", true);
        model("v2", false);

        clsModelService.activate("v2");

        assertThat(clsModelService.activeKey()).isEqualTo("v2");
        assertThat(repository.findAllByOrderByIdAsc())
                .filteredOn(ClsModel::isActive)
                .extracting(ClsModel::getModelKey)
                .containsExactly("v2");
    }

    @Test
    void activatingSameModelKeepsItActive() {
        model("v1", true);
        model("v2", false);

        clsModelService.activate("v1");

        assertThat(clsModelService.activeKey()).isEqualTo("v1");
    }

    @Test
    void unknownModelIsRejected() {
        assertThatThrownBy(() -> clsModelService.activate("nope"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("分类模型不存在");
    }

    @Test
    void activateRejectsModelThatIsNotLoaded() {
        model("v1", true);
        model("v2", false);
        when(aiClient.clsModelsLoaded()).thenReturn(Map.of("v1", true, "v2", false));

        assertThatThrownBy(() -> clsModelService.activate("v2"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("未加载");
    }

    private ClsModel model(String key, boolean active) {
        ClsModel model = new ClsModel();
        model.setModelKey(key);
        model.setModelName("model-" + key);
        model.setImgsz(224);
        model.setExpandRatio(BigDecimal.ZERO);
        model.setActive(active);
        return repository.save(model);
    }
}
