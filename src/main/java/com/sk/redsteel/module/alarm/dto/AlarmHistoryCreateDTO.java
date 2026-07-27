package com.sk.redsteel.module.alarm.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 新增告警历史参数
 *
 * @author zzy
 */
@Schema(description = "新增告警历史参数")
@Data
public class AlarmHistoryCreateDTO {

    @Schema(description = "炉号", example = "F2026061001")
    @NotBlank(message = "炉号不能为空")
    @Size(max = 64, message = "炉号长度不能超过 64")
    private String furnaceNo;

    @Schema(description = "坯号", example = "B2026061001")
    @NotBlank(message = "坯号不能为空")
    @Size(max = 64, message = "坯号长度不能超过 64")
    private String billetNo;

    @Schema(description = "检测时间", example = "2026-06-10 16:14:11")
    @NotNull(message = "检测时间不能为空")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @Schema(description = "检测明细")
    @Valid
    @NotEmpty(message = "检测明细不能为空")
    private List<AlarmHistoryDetailCreateDTO> details;
}
