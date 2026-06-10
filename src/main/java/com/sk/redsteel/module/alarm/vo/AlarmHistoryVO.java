package com.sk.redsteel.module.alarm.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 告警历史列表返回对象
 *
 * @author zzy
 */
@Schema(description = "告警历史列表返回对象")
@Data
public class AlarmHistoryVO {

    @Schema(description = "告警历史ID", example = "1")
    private Long id;

    @Schema(description = "炉号", example = "F001")
    private String furnaceNo;

    @Schema(description = "坯号", example = "B001")
    private String billetNo;

    @Schema(description = "有无缺陷：0无，1有", example = "1")
    private Integer hasDefect;

    @Schema(description = "缺陷数量", example = "3")
    private Integer defectCount;

    @Schema(description = "检测时间")
    private LocalDateTime createTime;
}
