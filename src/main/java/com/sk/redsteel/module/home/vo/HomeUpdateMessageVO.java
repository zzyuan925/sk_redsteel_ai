package com.sk.redsteel.module.home.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 首页 WebSocket 更新消息
 *
 * @author zzy
 */
@Schema(description = "首页 WebSocket 更新消息")
@Data
public class HomeUpdateMessageVO {

    @Schema(description = "最新检测记录")
    private HomeLatestDetectionVO latestDetection;

    @Schema(description = "首页统计")
    private HomeStatisticsVO statistics;
}
