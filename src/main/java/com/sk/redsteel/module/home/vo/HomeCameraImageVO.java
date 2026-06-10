package com.sk.redsteel.module.home.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 首页摄像头最新图片返回对象
 *
 * @author zzy
 */
@Schema(description = "首页摄像头最新图片返回对象")
@Data
public class HomeCameraImageVO {

    @Schema(description = "明细ID", example = "1")
    private Long detailId;

    @Schema(description = "摄像头ID", example = "1")
    private Long cameraId;

    @Schema(description = "摄像头名称", example = "1号摄像头")
    private String cameraName;

    @Schema(description = "摄像头代号", example = "CAM001")
    private String cameraCode;

    @Schema(description = "摄像头IP", example = "192.168.1.101")
    private String cameraIp;

    @Schema(description = "缺陷数量", example = "1")
    private Integer defectCount;

    @Schema(description = "缺陷位置", example = "x=120,y=80,w=35,h=20")
    private String defectPosition;

    @Schema(description = "图片地址", example = "/images/alarm/20260610/1.jpg")
    private String imageUrl;

    @Schema(description = "检测时间")
    private LocalDateTime createTime;
}
