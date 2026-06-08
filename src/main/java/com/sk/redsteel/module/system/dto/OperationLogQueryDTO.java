package com.sk.redsteel.module.system.dto;

import com.sk.redsteel.common.page.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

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
}
