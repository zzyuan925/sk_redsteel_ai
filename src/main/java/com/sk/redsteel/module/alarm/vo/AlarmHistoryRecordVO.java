package com.sk.redsteel.module.alarm.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 告警历史明细记录返回对象
 *
 * @author zzy
 */
@Schema(description = "告警历史明细记录返回对象")
@Data
public class AlarmHistoryRecordVO {

    @Schema(description = "明细ID", example = "1")
    private Long id;

    @Schema(description = "告警历史ID", example = "1")
    private Long historyId;

    @Schema(description = "摄像头ID", example = "1")
    private Long cameraId;

    @Schema(description = "摄像头名称", example = "1号摄像头")
    private String cameraName;

    @Schema(description = "摄像头代号", example = "CAM001")
    private String cameraCode;

    @Schema(description = "摄像头IP", example = "192.168.1.10")
    private String cameraIp;

    @Schema(description = "缺陷数量", example = "1")
    private Integer defectCount;

    @Schema(description = "缺陷位置", example = "200")
    private String defectPosition;

    @Schema(description = "图片地址", example = "/images/alarm/20260610/1.jpg")
    private String imageUrl;

    @Schema(description = "检测时间")
    private LocalDateTime createTime;
}
