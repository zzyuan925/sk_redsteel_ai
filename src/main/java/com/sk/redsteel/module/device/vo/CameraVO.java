package com.sk.redsteel.module.device.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 摄像头返回对象
 *
 * @author zzy
 */
@Schema(description = "摄像头返回对象")
@Data
public class CameraVO {

    @Schema(description = "摄像头ID", example = "1")
    private Long id;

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

    @Schema(description = "创建人ID", example = "1")
    private Long createBy;

    @Schema(description = "修改人ID", example = "1")
    private Long updateBy;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "修改时间")
    private LocalDateTime updateTime;
}
