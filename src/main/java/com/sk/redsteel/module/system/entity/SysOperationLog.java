package com.sk.redsteel.module.system.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 操作日志实体
 *
 * 不启用逻辑删除，日志直接物理删除。
 *
 * @author zzy
 */
@Data
@Schema(description = "操作日志实体")
@TableName("sys_operation_log")
public class SysOperationLog {

    @Schema(description = "日志ID", example = "1")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "用户ID", example = "1")
    private Long userId;

    @Schema(description = "用户名", example = "admin")
    private String username;

    @Schema(description = "IP地址", example = "127.0.0.1")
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

    @Schema(description = "类方法", example = "com.sk.redsteel.module.system.controller.SysUserController.page")
    private String classMethod;

    @Schema(description = "请求参数")
    private String params;

    @Schema(description = "返回结果")
    private String result;

    @Schema(description = "错误信息")
    private String errorMessage;

    @Schema(description = "状态：1成功，0失败", example = "1")
    private Integer status;

    @Schema(description = "耗时，毫秒", example = "20")
    private Long costTime;

    @Schema(description = "操作时间")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
