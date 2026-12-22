package com.birdvision.admin;

import com.birdvision.common.ApiResponse;
import com.birdvision.model.ClsModelService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 分类模型管理：查看当前激活的模型，并手动切换 v1/v2。
 * 切换后新的识别走被选中的模型，历史识别记录不受影响。
 */
@RestController
@RequestMapping("/api/admin/models")
public class AdminModelController {

    private final ClsModelService clsModelService;
    private final OperationLogService operationLogService;

    public AdminModelController(ClsModelService clsModelService, OperationLogService operationLogService) {
        this.clsModelService = clsModelService;
        this.operationLogService = operationLogService;
    }

    @GetMapping
    public ApiResponse<ClsModelService.ModelOverview> list() {
        return ApiResponse.ok(clsModelService.overview());
    }

    @PostMapping("/{key}/activate")
    public ApiResponse<ClsModelService.ModelOverview> activate(
            Authentication authentication,
            @PathVariable String key) {
        clsModelService.activate(key);
        operationLogService.record(
                authentication.getName(),
                "SWITCH_CLS_MODEL",
                "CLS_MODEL",
                null,
                "切换分类模型为 " + key);
        return ApiResponse.ok("分类模型已切换", clsModelService.overview());
    }
}
