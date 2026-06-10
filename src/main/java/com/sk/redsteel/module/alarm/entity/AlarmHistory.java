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
 * 告警历史主表实体
 *
 * @author zzy
 */
@Data
@Schema(description = "告警历史主表实体")
@TableName("alarm_history")
public class AlarmHistory {

    @Schema(description = "告警历史ID", example = "1")
    @TableId(type = IdType.AUTO)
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
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
