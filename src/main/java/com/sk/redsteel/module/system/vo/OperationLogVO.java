package com.sk.redsteel.module.system.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 操作日志返回对象
 *
 * @author zzy
 */
@Schema(description = "操作日志返回对象")
@Data
public class OperationLogVO {

    @Schema(description = "日志ID", example = "1")
    private Long id;

    @Schema(description = "用户ID", example = "1")
    private Long userId;

    @Schema(description = "用户名", example = "admin")
    private String username;

    @Schema(description = "IP", example = "127.0.0.1")
    private String ip;

    @Schema(description = "请求方式", example = "GET")
    private String requestMethod;

    @Schema(description = "请求接口", example = "/system/user/page")
    private String requestUri;

    @Schema(description = "模块", example = "用户管理")
    private String module;

    @Schema(description = "操作名称", example = "分页查询用户")
    private String operationName;

    @Schema(description = "操作类型", example = "查询")
    private String operationType;

    @Schema(description = "方法名", example = "com.sk.redsteel.module.system.controller.SysUserController.page")
    private String classMethod;

    @Schema(description = "参数")
    private String params;

    @Schema(description = "结果")
    private String result;

    @Schema(description = "错误信息")
    private String errorMessage;

    @Schema(description = "状态：1成功，0失败", example = "1")
    private Integer status;

    @Schema(description = "耗时，毫秒", example = "20")
    private Long costTime;

    @Schema(description = "操作时间")
    private LocalDateTime createTime;
}
