package com.sk.redsteel.module.system.controller;

import com.sk.redsteel.common.page.PageResult;
import com.sk.redsteel.common.result.Result;
import com.sk.redsteel.module.system.dto.OperationLogQueryDTO;
import com.sk.redsteel.module.system.service.SysOperationLogService;
import com.sk.redsteel.module.system.vo.OperationLogVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 操作日志管理
 *
 * @author zzy
 */
@Tag(name = "操作日志管理模块", description = "操作日志分页查询和删除")
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/system/operation-log")
public class SysOperationLogController {

    private final SysOperationLogService sysOperationLogService;

    @Operation(summary = "分页查询操作日志", description = "根据用户名、IP、接口、模块、操作类型进行分页查询")
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('system:log:list')")
    public Result<PageResult<OperationLogVO>> page(@ParameterObject @Validated OperationLogQueryDTO queryDTO) {
        return Result.success(sysOperationLogService.pageOperationLogs(queryDTO));
    }

    @Operation(summary = "删除操作日志", description = "根据 ID 物理删除操作日志")
    @Parameter(name = "id", description = "日志ID", required = true, example = "1")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:log:delete')")
    public Result<Void> delete(@PathVariable @NotNull(message = "日志ID不能为空") Long id) {
        sysOperationLogService.deleteOperationLog(id);
        return Result.success();
    }
}
