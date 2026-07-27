package com.sk.redsteel.module.device.controller;

import com.sk.redsteel.common.log.OperationLog;
import com.sk.redsteel.common.log.OperationType;
import com.sk.redsteel.common.page.PageResult;
import com.sk.redsteel.common.result.Result;
import com.sk.redsteel.module.device.dto.CameraCreateDTO;
import com.sk.redsteel.module.device.dto.CameraQueryDTO;
import com.sk.redsteel.module.device.dto.CameraUpdateStatusDTO;
import com.sk.redsteel.module.device.dto.CameraUpdateDTO;
import com.sk.redsteel.module.device.service.SysCameraService;
import com.sk.redsteel.module.device.vo.CameraVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 摄像头管理
 *
 * @author zzy
 */
@Tag(name = "摄像头管理模块", description = "摄像头的增删改查及分页查询")
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/camera")
public class SysCameraController {

    private final SysCameraService sysCameraService;

    @OperationLog(module = "摄像头管理", name = "分页查询摄像头", type = OperationType.QUERY, recordResult = false)
    @Operation(summary = "分页查询摄像头", description = "根据名称、代号、IP、状态进行分页查询")
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('camera:list')")
    public Result<PageResult<CameraVO>> page(@ParameterObject @Validated CameraQueryDTO queryDTO) {
        return Result.success(sysCameraService.pageCameras(queryDTO));
    }

    @OperationLog(module = "摄像头管理", name = "获取摄像头详情", type = OperationType.QUERY, recordResult = false)
    @Operation(summary = "获取摄像头详情")
    @Parameter(name = "id", description = "摄像头ID", required = true, example = "1")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('camera:detail')")
    public Result<CameraVO> getById(@PathVariable @NotNull(message = "摄像头ID不能为空") Long id) {
        return Result.success(sysCameraService.getCameraById(id));
    }

    @OperationLog(module = "摄像头管理", name = "创建摄像头", type = OperationType.CREATE)
    @Operation(summary = "创建摄像头", description = "新增摄像头，成功后返回主键ID")
    @PostMapping
    @PreAuthorize("hasAuthority('camera:create')")
    public Result<Long> create(@RequestBody @Valid CameraCreateDTO createDTO) {
        return Result.success(sysCameraService.createCamera(createDTO));
    }

    @OperationLog(module = "摄像头管理", name = "修改摄像头", type = OperationType.UPDATE, recordResult = false)
    @Operation(summary = "修改摄像头", description = "根据 ID 修改摄像头名称、代号、IP 和曝光值")
    @PutMapping
    @PreAuthorize("hasAuthority('camera:update')")
    public Result<Void> update(@RequestBody @Valid CameraUpdateDTO updateDTO) {
        sysCameraService.updateCamera(updateDTO);
        return Result.success();
    }

    @OperationLog(module = "摄像头管理", name = "修改摄像头状态", type = OperationType.UPDATE, recordResult = false)
    @Operation(summary = "修改摄像头状态", description = "根据 ID 单独修改摄像头启用状态")
    @Parameter(name = "id", description = "摄像头ID", required = true, example = "1")
    @PutMapping("/{id}/status")
    @PreAuthorize("hasAuthority('camera:update')")
    public Result<Void> updateStatus(@PathVariable @NotNull(message = "摄像头ID不能为空") Long id,
                                     @RequestBody @Valid CameraUpdateStatusDTO updateStatusDTO) {
        sysCameraService.updateCameraStatus(id, updateStatusDTO);
        return Result.success();
    }

    @OperationLog(module = "摄像头管理", name = "删除摄像头", type = OperationType.DELETE, recordResult = false)
    @Operation(summary = "逻辑删除摄像头", description = "根据 ID 逻辑删除摄像头")
    @Parameter(name = "id", description = "摄像头ID", required = true, example = "1")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('camera:delete')")
    public Result<Void> delete(@PathVariable @NotNull(message = "摄像头ID不能为空") Long id) {
        sysCameraService.deleteCamera(id);
        return Result.success();
    }
}
