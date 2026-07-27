package com.sk.redsteel.module.device.service;

import com.sk.redsteel.common.page.PageResult;
import com.sk.redsteel.module.device.dto.CameraCreateDTO;
import com.sk.redsteel.module.device.dto.CameraQueryDTO;
import com.sk.redsteel.module.device.dto.CameraUpdateDTO;
import com.sk.redsteel.module.device.dto.CameraUpdateStatusDTO;
import com.sk.redsteel.module.device.vo.CameraVO;

/**
 * 摄像头服务
 *
 * @author zzy
 */
public interface SysCameraService {

    /**
     * 分页查询摄像头
     */
    PageResult<CameraVO> pageCameras(CameraQueryDTO queryDTO);

    /**
     * 获取摄像头详情
     */
    CameraVO getCameraById(Long id);

    /**
     * 创建摄像头
     */
    Long createCamera(CameraCreateDTO createDTO);

    /**
     * 修改摄像头
     */
    void updateCamera(CameraUpdateDTO updateDTO);

    /**
     * 单独修改摄像头状态
     */
    void updateCameraStatus(Long id, CameraUpdateStatusDTO updateStatusDTO);

    /**
     * 删除摄像头
     */
    void deleteCamera(Long id);
}
