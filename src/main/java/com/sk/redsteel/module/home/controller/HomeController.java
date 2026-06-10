package com.sk.redsteel.module.home.controller;

import com.sk.redsteel.common.log.OperationLog;
import com.sk.redsteel.common.log.OperationType;
import com.sk.redsteel.common.result.Result;
import com.sk.redsteel.module.home.service.HomeService;
import com.sk.redsteel.module.home.vo.HomeLatestDetectionVO;
import com.sk.redsteel.module.home.vo.HomeStatisticsVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 首页
 *
 * @author zzy
 */
@Tag(name = "首页模块", description = "首页检测记录和统计查询")
@RestController
@RequiredArgsConstructor
@RequestMapping("/home")
public class HomeController {

    private final HomeService homeService;

    @OperationLog(module = "首页", name = "查询首页最新检测记录", type = OperationType.QUERY, recordResult = false)
    @Operation(summary = "查询首页最新检测记录", description = "查询最新一条检测记录，以及该记录下每个摄像头最新的一张图片")
    @GetMapping("/latest")
    @PreAuthorize("hasAuthority('home:latest')")
    public Result<HomeLatestDetectionVO> latest() {
        return Result.success(homeService.getLatestDetection());
    }

    @OperationLog(module = "首页", name = "查询首页统计", type = OperationType.QUERY, recordResult = false)
    @Operation(summary = "查询首页统计", description = "查询当前周和当前年的缺陷数量统计")
    @GetMapping("/statistics")
    @PreAuthorize("hasAuthority('home:statistics')")
    public Result<HomeStatisticsVO> statistics() {
        return Result.success(homeService.getStatistics());
    }
}
