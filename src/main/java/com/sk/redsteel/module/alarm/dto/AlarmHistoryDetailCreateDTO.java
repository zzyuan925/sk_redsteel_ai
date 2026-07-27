package com.sk.redsteel.module.alarm.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 新增告警历史明细参数
 *
 * @author zzy
 */
@Schema(description = "新增告警历史明细参数")
@Data
public class AlarmHistoryDetailCreateDTO {

    @Schema(description = "摄像头ID", example = "1")
    @NotNull(message = "摄像头ID不能为空")
    private Long cameraId;

    @Schema(description = "缺陷数量", example = "1")
    @NotNull(message = "缺陷数量不能为空")
    @Min(value = 0, message = "缺陷数量不能小于 0")
    private Integer defectCount;

    @Schema(description = "检测时间", example = "2026-06-10 16:14:11")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "缺陷位置", example = "x=120,y=80,w=35,h=20")
    @Size(max = 255, message = "缺陷位置长度不能超过 255")
    private String defectPosition;

    @Schema(description = "图片地址", example = "/images/alarm/20260610/1.jpg")
    @Size(max = 500, message = "图片地址长度不能超过 500")
    private String imageUrl;
}
