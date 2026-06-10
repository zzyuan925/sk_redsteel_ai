package com.sk.redsteel.module.device.dto;

import com.sk.redsteel.common.enums.StatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 新增摄像头参数
 *
 * @author zzy
 */
@Schema(description = "新增摄像头参数")
@Data
public class CameraCreateDTO {

    @Schema(description = "摄像头名称", example = "1号摄像头")
    @NotBlank(message = "摄像头名称不能为空")
    @Size(max = 64, message = "摄像头名称长度不能超过 64")
    private String name;

    @Schema(description = "摄像头代号", example = "CAM001")
    @NotBlank(message = "摄像头代号不能为空")
    @Size(max = 64, message = "摄像头代号长度不能超过 64")
    private String code;

    @Schema(description = "IP地址", example = "192.168.1.10")
    @NotBlank(message = "IP地址不能为空")
    @Size(max = 64, message = "IP地址长度不能超过 64")
    @Pattern(regexp = "^(25[0-5]|2[0-4]\\d|1\\d{2}|[1-9]?\\d)\\.(25[0-5]|2[0-4]\\d|1\\d{2}|[1-9]?\\d)\\.(25[0-5]|2[0-4]\\d|1\\d{2}|[1-9]?\\d)\\.(25[0-5]|2[0-4]\\d|1\\d{2}|[1-9]?\\d)$", message = "IP地址格式不正确")
    private String ip;

    @Schema(description = "曝光值", example = "100")
    @NotNull(message = "曝光值不能为空")
    @Min(value = 0, message = "曝光值不能小于 0")
    @Max(value = 1000000, message = "曝光值不能超过 1000000")
    private Integer exposureValue;

    @Schema(description = "状态：0禁用，1启用", example = "1")
    private Integer status = StatusEnum.ENABLED.getCode();
}
