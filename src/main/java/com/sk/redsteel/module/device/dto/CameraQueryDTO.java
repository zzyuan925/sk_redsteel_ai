package com.sk.redsteel.module.device.dto;

import com.sk.redsteel.common.page.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 摄像头查询参数
 *
 * @author zzy
 */
@EqualsAndHashCode(callSuper = true)
@Schema(description = "摄像头查询参数")
@Data
public class CameraQueryDTO extends PageQuery {

    @Schema(description = "摄像头名称", example = "1号摄像头")
    @Size(max = 64, message = "摄像头名称长度不能超过 64")
    private String name;

    @Schema(description = "摄像头代号", example = "CAM001")
    @Size(max = 64, message = "摄像头代号长度不能超过 64")
    private String code;

    @Schema(description = "IP地址", example = "192.168.1.10")
    @Size(max = 64, message = "IP地址长度不能超过 64")
    private String ip;

    @Schema(description = "状态：0禁用，1启用", example = "1")
    private Integer status;
}
