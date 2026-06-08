package com.sk.redsteel.module.system.dto;

import com.sk.redsteel.common.page.PageQuery;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 操作日志分页查询参数
 *
 * @author zzy
 */
@Schema(description = "操作日志分页查询参数")
@Data
@EqualsAndHashCode(callSuper = true)
public class OperationLogQueryDTO extends PageQuery {

    @Schema(description = "用户名", example = "admin")
    private String username;

    @Schema(description = "IP", example = "127.0.0.1")
    private String ip;

    @Schema(description = "请求接口", example = "/system/user/page")
    private String requestUri;

    @Schema(description = "模块名", example = "用户管理")
    private String module;

    @Schema(description = "操作类型", example = "新增")
    private String operationType;
    
    @Schema(description = "操作名称", example = "分页查询用户")
    private String operationName;
    
    @Schema(description = "状态：1成功，0失败", example = "1")
    private Integer status;

    @Schema(description = "开始时间", example = "2026-06-08 00:00:00")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @Schema(description = "结束时间", example = "2026-06-08 23:59:59")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
}
