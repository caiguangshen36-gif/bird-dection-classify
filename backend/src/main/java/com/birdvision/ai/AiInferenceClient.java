package com.birdvision.ai;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class AiInferenceClient {

    private final RestClient restClient;

    /**
     * 调用失败后立即结束，不自动重试。读取超时发生时，模型可能已经完成计算，
     * 再次请求会造成重复推理。识别记录会记为失败，由用户手动重新识别。
     */
    public AiInferenceClient(
            RestClient.Builder builder,
            @Value("${app.ai-service.base-url:http://localhost:8000}") String baseUrl,
            @Value("${app.ai-service.connect-timeout-ms:3000}") int connectTimeoutMs,
            @Value("${app.ai-service.read-timeout-ms:60000}") int readTimeoutMs) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofMillis(connectTimeoutMs));
        requestFactory.setReadTimeout(Duration.ofMillis(readTimeoutMs));
        this.restClient = builder.baseUrl(baseUrl).requestFactory(requestFactory).build();
    }

    public PredictionResponse predict(Path imagePath, String clsModelKey) {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new FileSystemResource(imagePath));
        try {
            PredictionResponse response = restClient.post()
                    .uri(uriBuilder -> uriBuilder
                            .path("/predict")
                            .queryParam("clsModel", clsModelKey)
                            .build())
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(body)
                    .retrieve()
                    .body(PredictionResponse.class);
            if (response == null || !response.success()) {
                throw new AiServiceException("AI 服务未返回有效识别结果");
            }
            return response;
        } catch (RestClientException exception) {
            throw new AiServiceException("AI 推理服务暂时不可用", exception);
        }
    }

    /**
     * 读取 AI 服务各分类模型的加载状态（key -> 是否已加载）。失败或服务不可用时
     * 返回空 Map（调用方据此显示"未知"），不影响主流程。
     */
    public Map<String, Boolean> clsModelsLoaded() {
        try {
            ModelsInfo response = restClient.get()
                    .uri("/models")
                    .retrieve()
                    .body(ModelsInfo.class);
            if (response == null || response.classification() == null) {
                return Map.of();
            }
            Map<String, Boolean> loaded = new LinkedHashMap<>();
            for (ClsModelRuntime model : response.classification()) {
                if (model.key() != null) {
                    loaded.put(model.key(), model.loaded());
                }
            }
            return loaded;
        } catch (RestClientException exception) {
            return Map.of();
        }
    }

    /**
     * 读取 AI 服务某个分类模型的版本号（如 self-trained-v2）。失败或未知 key 返回 null，
     * 调用方据此回退到 /model-info 的兜底版本串。
     */
    public String clsVersion(String key) {
        try {
            ModelsInfo response = restClient.get()
                    .uri("/models")
                    .retrieve()
                    .body(ModelsInfo.class);
            if (response == null || response.classification() == null) {
                return null;
            }
            return response.classification().stream()
                    .filter(model -> key != null && key.equals(model.key()))
                    .map(ClsModelRuntime::version)
                    .findFirst()
                    .orElse(null);
        } catch (RestClientException exception) {
            return null;
        }
    }

    public ModelInfo modelInfo() {
        try {
            ModelInfo response = restClient.get()
                    .uri("/model-info")
                    .retrieve()
                    .body(ModelInfo.class);
            if (response == null || response.classes().isEmpty()) {
                throw new AiServiceException("AI 服务未返回模型类别");
            }
            return response;
        } catch (RestClientException exception) {
            throw new AiServiceException("AI 推理服务暂时不可用", exception);
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ModelsInfo(List<ClsModelRuntime> classification) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ClsModelRuntime(String key, String version, Boolean loaded) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ModelInfo(String modelVersion, List<ModelClass> classes) {

        public ModelInfo {
            classes = classes == null ? List.of() : List.copyOf(classes);
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ModelClass(
            Integer classId,
            String speciesName,
            String englishName,
            String scientificName,
            String description) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PredictionResponse(
            boolean success,
            Long inferenceTimeMs,
            String modelVersion,
            List<Prediction> detections) {

        public PredictionResponse {
            detections = detections == null ? List.of() : List.copyOf(detections);
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Prediction(
            Integer classId,
            String speciesName,
            BigDecimal confidence,
            BigDecimal detConf,
            BigDecimal clsConf,
            BoundingBox bbox) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record BoundingBox(
            BigDecimal x1,
            BigDecimal y1,
            BigDecimal x2,
            BigDecimal y2) {
    }
}
