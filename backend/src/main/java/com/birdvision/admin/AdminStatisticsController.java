package com.birdvision.admin;

import com.birdvision.common.ApiResponse;
import com.birdvision.statistics.StatisticsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/statistics")
public class AdminStatisticsController {

    private final StatisticsService statisticsService;

    public AdminStatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping
    public ApiResponse<StatisticsService.StatisticsView> global(
            @RequestParam(defaultValue = "day") String granularity) {
        return ApiResponse.ok(statisticsService.global(granularity));
    }
}
