package com.birdvision.admin;

import com.birdvision.common.ApiResponse;
import com.birdvision.common.BusinessException;
import com.birdvision.common.PageResponse;
import com.birdvision.species.SpeciesService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/admin/species")
public class AdminSpeciesController {

    private final SpeciesService speciesService;
    private final OperationLogService operationLogService;

    public AdminSpeciesController(SpeciesService speciesService, OperationLogService operationLogService) {
        this.speciesService = speciesService;
        this.operationLogService = operationLogService;
    }

    @GetMapping
    public ApiResponse<PageResponse<SpeciesService.SpeciesView>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Boolean enabled,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(speciesService.listAdmin(keyword, enabled, page, size));
    }

    @GetMapping("/consistency")
    public ApiResponse<SpeciesService.ConsistencyReport> consistency() {
        return ApiResponse.ok(speciesService.checkConsistency());
    }

    @PostMapping("/import")
    public ApiResponse<SpeciesService.ImportResult> importModel(Authentication authentication) {
        SpeciesService.ImportResult result = speciesService.importModelClasses();
        operationLogService.record(
                authentication.getName(),
                "IMPORT_SPECIES",
                "SPECIES_IMPORT",
                null,
                "导入模型类别，新增 " + result.created() + "，跳过 " + result.skipped());
        return ApiResponse.ok("模型类别已导入", result);
    }

    @GetMapping("/{id}")
    public ApiResponse<SpeciesService.SpeciesView> detail(@PathVariable Long id) {
        return ApiResponse.ok(speciesService.getAdmin(id));
    }

    @PostMapping
    public ApiResponse<SpeciesService.SpeciesView> create(
            Authentication authentication,
            @Valid @RequestBody SaveSpeciesRequest request) {
        SpeciesService.SpeciesView species = speciesService.create(request.toCommand());
        operationLogService.record(
                authentication.getName(),
                "CREATE_SPECIES",
                "SPECIES",
                species.id(),
                "新增鸟种 " + species.chineseName());
        return ApiResponse.ok("鸟种已创建", species);
    }

    @PutMapping("/{id}")
    public ApiResponse<SpeciesService.SpeciesView> update(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody SaveSpeciesRequest request) {
        SpeciesService.SpeciesView species = speciesService.update(id, request.toCommand());
        operationLogService.record(
                authentication.getName(),
                "UPDATE_SPECIES",
                "SPECIES",
                species.id(),
                "修改鸟种 " + species.chineseName());
        return ApiResponse.ok("鸟种已更新", species);
    }

    @PutMapping("/{id}/status")
    public ApiResponse<SpeciesService.SpeciesView> updateStatus(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody UpdateStatusRequest request) {
        SpeciesService.SpeciesView species = speciesService.updateStatus(id, request.enabled());
        operationLogService.record(
                authentication.getName(),
                "UPDATE_SPECIES_STATUS",
                "SPECIES",
                species.id(),
                (request.enabled() ? "启用鸟种 " : "禁用鸟种 ") + species.chineseName());
        return ApiResponse.ok("鸟种状态已更新", species);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(Authentication authentication, @PathVariable Long id) {
        String name = speciesService.delete(id);
        operationLogService.record(
                authentication.getName(),
                "DELETE_SPECIES",
                "SPECIES",
                id,
                "删除鸟种 " + name);
        return ApiResponse.ok("鸟种已删除", null);
    }

    @DeleteMapping
    public ApiResponse<Void> clearAll(
            Authentication authentication,
            @RequestParam(required = false) String confirm) {
        if (!"all".equals(confirm)) {
            throw BusinessException.badRequest("清空图鉴是不可逆操作，请显式确认（?confirm=all）");
        }
        int count = speciesService.clearAll();
        operationLogService.record(
                authentication.getName(),
                "CLEAR_SPECIES",
                "SPECIES",
                null,
                "清空图鉴 " + count + " 个鸟种");
        return ApiResponse.ok("图鉴已清空", null);
    }

    @PostMapping("/{id}/image")
    public ApiResponse<SpeciesService.SpeciesView> uploadImage(
            Authentication authentication,
            @PathVariable Long id,
            @RequestPart("file") MultipartFile file) {
        SpeciesService.SpeciesView species = speciesService.uploadImage(id, file);
        operationLogService.record(
                authentication.getName(),
                "UPLOAD_SPECIES_IMAGE",
                "SPECIES",
                species.id(),
                "上传鸟种示例图片 " + species.chineseName());
        return ApiResponse.ok("示例图片已更新", species);
    }

    @GetMapping("/{id}/image")
    public ResponseEntity<Resource> image(@PathVariable Long id) {
        SpeciesService.ImageResource image = speciesService.openAdminImage(id);
        ContentDisposition disposition = ContentDisposition.inline()
                .filename(image.filename(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(image.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(new FileSystemResource(image.path()));
    }

    public record SaveSpeciesRequest(
            @NotNull(message = "类别编号不能为空")
            @Min(value = 0, message = "类别编号不能小于 0")
            Integer classId,
            @NotBlank(message = "中文名不能为空")
            @Size(max = 100, message = "中文名不能超过 100 字")
            String chineseName,
            @Size(max = 100, message = "英文名不能超过 100 字")
            String englishName,
            @Size(max = 150, message = "学名不能超过 150 字")
            String scientificName,
            @Size(max = 5000, message = "简介不能超过 5000 字")
            String description,
            @Size(max = 5000, message = "分布不能超过 5000 字")
            String distribution) {

        private SpeciesService.SpeciesCommand toCommand() {
            return new SpeciesService.SpeciesCommand(
                    classId, chineseName, englishName, scientificName, description, distribution);
        }
    }

    public record UpdateStatusRequest(@NotNull(message = "鸟种状态不能为空") Boolean enabled) {
    }
}
