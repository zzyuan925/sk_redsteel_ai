package com.sk.redsteel.module.alarm.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.sk.redsteel.common.page.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 告警历史查询参数
 *
 * @author zzy
 */
@EqualsAndHashCode(callSuper = true)
@Schema(description = "告警历史查询参数")
@Data
public class AlarmHistoryQueryDTO extends PageQuery {

    @Schema(description = "炉号", example = "F001")
    @Size(max = 64, message = "炉号长度不能超过 64")
    private String furnaceNo;

    @Schema(description = "坯号", example = "B001")
    @Size(max = 64, message = "坯号长度不能超过 64")
    private String billetNo;

    @Schema(description = "有无缺陷：0无，1有", example = "1")
    private Integer hasDefect;

    @Schema(description = "检测开始时间", example = "2026-06-10 00:00:00")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @Schema(description = "检测结束时间", example = "2026-06-10 23:59:59")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
}
