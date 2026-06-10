package com.sk.redsteel.module.alarm.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 告警历史详情返回对象
 *
 * @author zzy
 */
@EqualsAndHashCode(callSuper = true)
@Schema(description = "告警历史详情返回对象")
@Data
public class AlarmHistoryDetailVO extends AlarmHistoryVO {

    @Schema(description = "明细记录")
    private List<AlarmHistoryRecordVO> records;
}
