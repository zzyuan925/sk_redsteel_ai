package com.sk.redsteel.module.device.dto;

import com.sk.redsteel.common.enums.StatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 修改摄像头状态参数
 *
 * @author zzy
 */
@Schema(description = "修改摄像头状态参数")
@Data
public class CameraUpdateStatusDTO {

    @Schema(description = "状态：0禁用，1启用", example = "1")
    @NotNull(message = "状态不能为空")
    private Integer status = StatusEnum.ENABLED.getCode();
}
