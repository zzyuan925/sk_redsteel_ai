package com.sk.redsteel.module.device.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sk.redsteel.common.enums.ResultCode;
import com.sk.redsteel.common.enums.StatusEnum;
import com.sk.redsteel.common.exception.BusinessException;
import com.sk.redsteel.common.page.PageResult;
import com.sk.redsteel.module.device.dto.CameraCreateDTO;
import com.sk.redsteel.module.device.dto.CameraQueryDTO;
import com.sk.redsteel.module.device.dto.CameraUpdateDTO;
import com.sk.redsteel.module.device.dto.CameraUpdateStatusDTO;
import com.sk.redsteel.module.device.entity.SysCamera;
import com.sk.redsteel.module.device.mapper.SysCameraMapper;
import com.sk.redsteel.module.device.service.SysCameraService;
import com.sk.redsteel.module.device.vo.CameraVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 摄像头服务实现
 *
 * @author zzy
 */
@Service
@RequiredArgsConstructor
public class SysCameraServiceImpl implements SysCameraService {

    private final SysCameraMapper sysCameraMapper;

    @Override
    public PageResult<CameraVO> pageCameras(CameraQueryDTO queryDTO) {
        Page<SysCamera> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());

        LambdaQueryWrapper<SysCamera> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(queryDTO.getName()), SysCamera::getName, queryDTO.getName())
                .like(StringUtils.hasText(queryDTO.getCode()), SysCamera::getCode, queryDTO.getCode())
                .like(StringUtils.hasText(queryDTO.getIp()), SysCamera::getIp, queryDTO.getIp())
                .eq(queryDTO.getStatus() != null, SysCamera::getStatus, queryDTO.getStatus())
                .orderByDesc(SysCamera::getCreateTime);

        Page<SysCamera> cameraPage = sysCameraMapper.selectPage(page, wrapper);
        IPage<CameraVO> voPage = cameraPage.convert(this::toVO);
        return PageResult.of(voPage);
    }

    @Override
    public CameraVO getCameraById(Long id) {
        SysCamera camera = sysCameraMapper.selectById(id);
        if (camera == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "摄像头不存在");
        }
        return toVO(camera);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createCamera(CameraCreateDTO createDTO) {
        validateStatus(createDTO.getStatus());

        String name = createDTO.getName().trim();
        String code = createDTO.getCode().trim();
        String ip = createDTO.getIp().trim();

        checkNameUnique(name, null);
        checkCodeUnique(code, null);

        SysCamera camera = new SysCamera();
        BeanUtils.copyProperties(createDTO, camera);
        camera.setName(name);
        camera.setCode(code);
        camera.setIp(ip);

        if (camera.getStatus() == null) {
            camera.setStatus(StatusEnum.ENABLED.getCode());
        }

        sysCameraMapper.insert(camera);
        return camera.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCamera(CameraUpdateDTO updateDTO) {
        SysCamera oldCamera = sysCameraMapper.selectById(updateDTO.getId());
        if (oldCamera == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "摄像头不存在");
        }

        String name = updateDTO.getName().trim();
        String code = updateDTO.getCode().trim();
        String ip = updateDTO.getIp().trim();

        checkNameUnique(name, updateDTO.getId());
        checkCodeUnique(code, updateDTO.getId());

        SysCamera camera = new SysCamera();
        camera.setId(updateDTO.getId());
        camera.setName(name);
        camera.setCode(code);
        camera.setIp(ip);
        camera.setExposureValue(updateDTO.getExposureValue());

        sysCameraMapper.updateById(camera);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCameraStatus(Long id, CameraUpdateStatusDTO updateStatusDTO) {
        SysCamera oldCamera = sysCameraMapper.selectById(id);
        if (oldCamera == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "摄像头不存在");
        }

        validateStatus(updateStatusDTO.getStatus());

        SysCamera camera = new SysCamera();
        camera.setId(id);
        camera.setStatus(updateStatusDTO.getStatus());
        sysCameraMapper.updateById(camera);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCamera(Long id) {
        SysCamera camera = sysCameraMapper.selectById(id);
        if (camera == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "摄像头不存在");
        }
        sysCameraMapper.deleteById(id);
    }

    private void validateStatus(Integer status) {
        if (status != null && !StatusEnum.isValid(status)) {
            throw new BusinessException("摄像头状态不合法");
        }
    }

    private void checkNameUnique(String name, Long excludeId) {
        LambdaQueryWrapper<SysCamera> wrapper = new LambdaQueryWrapper<SysCamera>()
                .eq(SysCamera::getName, name)
                .ne(excludeId != null, SysCamera::getId, excludeId);

        Long count = sysCameraMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BusinessException("摄像头名称已存在");
        }
    }

    private void checkCodeUnique(String code, Long excludeId) {
        LambdaQueryWrapper<SysCamera> wrapper = new LambdaQueryWrapper<SysCamera>()
                .eq(SysCamera::getCode, code)
                .ne(excludeId != null, SysCamera::getId, excludeId);

        Long count = sysCameraMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BusinessException("摄像头代号已存在");
        }
    }

    private CameraVO toVO(SysCamera camera) {
        CameraVO vo = new CameraVO();
        BeanUtils.copyProperties(camera, vo);
        return vo;
    }
}
