package com.sk.redsteel.module.device.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.sk.redsteel.common.core.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 摄像头实体
 *
 * @author zzy
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "摄像头实体")
@TableName("device_camera")
public class SysCamera extends BaseEntity {

    @Schema(description = "摄像头名称", example = "1号摄像头")
    private String name;

    @Schema(description = "摄像头代号", example = "CAM001")
    private String code;

    @Schema(description = "IP地址", example = "192.168.1.10")
    private String ip;

    @Schema(description = "曝光值", example = "100")
    private Integer exposureValue;

    @Schema(description = "状态：0禁用，1启用", example = "1")
    private Integer status;
}
