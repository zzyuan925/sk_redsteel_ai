package com.sk.redsteel.module.alarm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sk.redsteel.common.enums.ResultCode;
import com.sk.redsteel.common.exception.BusinessException;
import com.sk.redsteel.common.page.PageResult;
import com.sk.redsteel.module.alarm.dto.AlarmHistoryCreateDTO;
import com.sk.redsteel.module.alarm.dto.AlarmHistoryDetailCreateDTO;
import com.sk.redsteel.module.alarm.dto.AlarmHistoryQueryDTO;
import com.sk.redsteel.module.alarm.entity.AlarmHistory;
import com.sk.redsteel.module.alarm.entity.AlarmHistoryDetail;
import com.sk.redsteel.module.alarm.mapper.AlarmHistoryDetailMapper;
import com.sk.redsteel.module.alarm.mapper.AlarmHistoryMapper;
import com.sk.redsteel.module.alarm.service.AlarmHistoryService;
import com.sk.redsteel.module.home.service.HomeWebSocketSender;
import com.sk.redsteel.module.alarm.vo.AlarmHistoryDetailVO;
import com.sk.redsteel.module.alarm.vo.AlarmHistoryRecordVO;
import com.sk.redsteel.module.alarm.vo.AlarmHistoryVO;
import com.sk.redsteel.module.device.entity.SysCamera;
import com.sk.redsteel.module.device.mapper.SysCameraMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 告警历史服务实现
 *
 * @author zzy
 */
@Service
@RequiredArgsConstructor
public class AlarmHistoryServiceImpl implements AlarmHistoryService {

    private final AlarmHistoryMapper alarmHistoryMapper;

    private final AlarmHistoryDetailMapper alarmHistoryDetailMapper;

    private final SysCameraMapper sysCameraMapper;

    private final HomeWebSocketSender homeWebSocketSender;

    @Override
    public PageResult<AlarmHistoryVO> pageHistories(AlarmHistoryQueryDTO queryDTO) {
        Page<AlarmHistory> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());

        LambdaQueryWrapper<AlarmHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(queryDTO.getFurnaceNo()), AlarmHistory::getFurnaceNo, queryDTO.getFurnaceNo())
                .like(StringUtils.hasText(queryDTO.getBilletNo()), AlarmHistory::getBilletNo, queryDTO.getBilletNo())
                .eq(queryDTO.getHasDefect() != null, AlarmHistory::getHasDefect, queryDTO.getHasDefect())
                .ge(queryDTO.getStartTime() != null, AlarmHistory::getCreateTime, queryDTO.getStartTime())
                .le(queryDTO.getEndTime() != null, AlarmHistory::getCreateTime, queryDTO.getEndTime())
                .orderByDesc(AlarmHistory::getCreateTime);

        Page<AlarmHistory> historyPage = alarmHistoryMapper.selectPage(page, wrapper);
        IPage<AlarmHistoryVO> voPage = historyPage.convert(this::toVO);
        return PageResult.of(voPage);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createHistory(AlarmHistoryCreateDTO createDTO) {
        if (createDTO.getDetails() == null || createDTO.getDetails().isEmpty()) {
            throw new BusinessException("检测明细不能为空");
        }

        validateDetailCameras(createDTO.getDetails());

        int defectCount = createDTO.getDetails().stream()
                .map(AlarmHistoryDetailCreateDTO::getDefectCount)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .sum();

        AlarmHistory history = new AlarmHistory();
        history.setFurnaceNo(createDTO.getFurnaceNo().trim());
        history.setBilletNo(createDTO.getBilletNo().trim());
        history.setHasDefect(defectCount > 0 ? 1 : 0);
        history.setDefectCount(defectCount);
        history.setCreateTime(createDTO.getCreateTime());

        alarmHistoryMapper.insert(history);

        LocalDateTime historyTime = createDTO.getCreateTime();
        for (AlarmHistoryDetailCreateDTO detailDTO : createDTO.getDetails()) {
            AlarmHistoryDetail detail = new AlarmHistoryDetail();
            detail.setHistoryId(history.getId());
            detail.setCameraId(detailDTO.getCameraId());
            detail.setDefectCount(detailDTO.getDefectCount());
            detail.setDefectPosition(detailDTO.getDefectPosition());
            detail.setImageUrl(detailDTO.getImageUrl());
            detail.setCreateTime(detailDTO.getCreateTime() != null ? detailDTO.getCreateTime() : historyTime);
            alarmHistoryDetailMapper.insert(detail);
        }

        homeWebSocketSender.sendHomeUpdateToAll();
        return history.getId();
    }

    @Override
    public AlarmHistoryDetailVO getHistoryDetail(Long id) {
        AlarmHistory history = alarmHistoryMapper.selectById(id);
        if (history == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "历史记录不存在");
        }

        List<AlarmHistoryDetail> details = alarmHistoryDetailMapper.selectList(
                new LambdaQueryWrapper<AlarmHistoryDetail>()
                        .eq(AlarmHistoryDetail::getHistoryId, id)
                        .orderByAsc(AlarmHistoryDetail::getCameraId)
                        .orderByAsc(AlarmHistoryDetail::getId)
        );

        Map<Long, SysCamera> cameraMap = getCameraMap(details);

        AlarmHistoryDetailVO vo = new AlarmHistoryDetailVO();
        BeanUtils.copyProperties(history, vo);
        vo.setRecords(details.stream()
                .map(detail -> toRecordVO(detail, cameraMap.get(detail.getCameraId())))
                .toList());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteHistory(Long id) {
        AlarmHistory history = alarmHistoryMapper.selectById(id);
        if (history == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "历史记录不存在");
        }

        alarmHistoryDetailMapper.delete(new LambdaQueryWrapper<AlarmHistoryDetail>()
                .eq(AlarmHistoryDetail::getHistoryId, id));
        alarmHistoryMapper.deleteById(id);
    }

    private Map<Long, SysCamera> getCameraMap(List<AlarmHistoryDetail> details) {
        List<Long> cameraIds = details.stream()
                .map(AlarmHistoryDetail::getCameraId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        if (cameraIds.isEmpty()) {
            return Collections.emptyMap();
        }

        return sysCameraMapper.selectBatchIds(cameraIds).stream()
                .collect(Collectors.toMap(SysCamera::getId, Function.identity()));
    }

    private AlarmHistoryRecordVO toRecordVO(AlarmHistoryDetail detail, SysCamera camera) {
        AlarmHistoryRecordVO vo = new AlarmHistoryRecordVO();
        BeanUtils.copyProperties(detail, vo);

        if (camera != null) {
            vo.setCameraName(camera.getName());
            vo.setCameraCode(camera.getCode());
            vo.setCameraIp(camera.getIp());
        }

        return vo;
    }

    private AlarmHistoryVO toVO(AlarmHistory history) {
        AlarmHistoryVO vo = new AlarmHistoryVO();
        BeanUtils.copyProperties(history, vo);
        return vo;
    }

    private void validateDetailCameras(List<AlarmHistoryDetailCreateDTO> details) {
        List<Long> cameraIds = details.stream()
                .map(AlarmHistoryDetailCreateDTO::getCameraId)
                .distinct()
                .toList();

        List<SysCamera> cameras = sysCameraMapper.selectBatchIds(cameraIds);
        if (cameras.size() != cameraIds.size()) {
            throw new BusinessException("存在无效摄像头");
        }
    }
}
