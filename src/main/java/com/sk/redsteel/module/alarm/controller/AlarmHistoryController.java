package com.sk.redsteel.module.alarm.controller;

import com.sk.redsteel.common.log.OperationLog;
import com.sk.redsteel.common.log.OperationType;
import com.sk.redsteel.common.page.PageResult;
import com.sk.redsteel.common.result.Result;
import com.sk.redsteel.module.alarm.dto.AlarmHistoryCreateDTO;
import com.sk.redsteel.module.alarm.dto.AlarmHistoryQueryDTO;
import com.sk.redsteel.module.alarm.service.AlarmHistoryService;
import com.sk.redsteel.module.alarm.vo.AlarmHistoryDetailVO;
import com.sk.redsteel.module.alarm.vo.AlarmHistoryVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 告警历史
 *
 * @author zzy
 */
@Tag(name = "告警历史模块", description = "告警历史分页查询和详情查询")
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/history")
public class AlarmHistoryController {

    private final AlarmHistoryService alarmHistoryService;

    @OperationLog(module = "历史记录", name = "分页查询历史记录", type = OperationType.QUERY, recordResult = false)
    @Operation(summary = "分页查询历史记录", description = "根据炉号、坯号、有无缺陷、检测时间进行分页查询")
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('history:list')")
    public Result<PageResult<AlarmHistoryVO>> page(@ParameterObject @Validated AlarmHistoryQueryDTO queryDTO) {
        return Result.success(alarmHistoryService.pageHistories(queryDTO));
    }

    @Operation(summary = "新增历史记录", description = "新增一次检测记录及其明细，并推送首页 WebSocket 更新")
    @PostMapping
    public Result<Long> create(@RequestBody @Valid AlarmHistoryCreateDTO createDTO) {
        return Result.success(alarmHistoryService.createHistory(createDTO));
    }

    @OperationLog(module = "历史记录", name = "获取历史记录详情", type = OperationType.QUERY, recordResult = false)
    @Operation(summary = "获取历史记录详情", description = "根据 ID 查询一次检测下的明细记录")
    @Parameter(name = "id", description = "历史记录ID", required = true, example = "1")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('history:detail')")
    public Result<AlarmHistoryDetailVO> getById(@PathVariable @NotNull(message = "历史记录ID不能为空") Long id) {
        return Result.success(alarmHistoryService.getHistoryDetail(id));
    }

    @OperationLog(module = "历史记录", name = "删除历史记录", type = OperationType.DELETE, recordResult = false)
    @Operation(summary = "删除历史记录", description = "根据 ID 物理删除历史记录及其明细")
    @Parameter(name = "id", description = "历史记录ID", required = true, example = "1")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('history:delete')")
    public Result<Void> delete(@PathVariable @NotNull(message = "历史记录ID不能为空") Long id) {
        alarmHistoryService.deleteHistory(id);
        return Result.success();
    }
}
