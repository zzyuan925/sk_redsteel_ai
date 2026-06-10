package com.sk.redsteel.module.alarm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 告警历史明细实体
 *
 * @author zzy
 */
@Data
@Schema(description = "告警历史明细实体")
@TableName("alarm_history_detail")
public class AlarmHistoryDetail {

    @Schema(description = "明细ID", example = "1")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "告警历史ID", example = "1")
    private Long historyId;

    @Schema(description = "摄像头ID", example = "1")
    private Long cameraId;

    @Schema(description = "缺陷数量", example = "1")
    private Integer defectCount;

    @Schema(description = "缺陷位置", example = "200")
    private String defectPosition;

    @Schema(description = "图片地址", example = "/images/alarm/20260610/1.jpg")
    private String imageUrl;

    @Schema(description = "检测时间")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
