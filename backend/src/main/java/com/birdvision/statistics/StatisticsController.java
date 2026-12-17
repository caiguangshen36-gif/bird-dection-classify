package com.birdvision.statistics;

import com.birdvision.common.ApiResponse;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping
    public ApiResponse<StatisticsService.StatisticsView> mine(
            Authentication authentication,
            @RequestParam(defaultValue = "day") String granularity) {
        return ApiResponse.ok(statisticsService.forUser(authentication.getName(), granularity));
    }
}
