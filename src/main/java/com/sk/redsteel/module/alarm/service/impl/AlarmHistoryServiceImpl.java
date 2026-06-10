package com.sk.redsteel.module.alarm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sk.redsteel.common.enums.ResultCode;
import com.sk.redsteel.common.exception.BusinessException;
import com.sk.redsteel.common.page.PageResult;
import com.sk.redsteel.module.alarm.dto.AlarmHistoryQueryDTO;
import com.sk.redsteel.module.alarm.entity.AlarmHistory;
import com.sk.redsteel.module.alarm.entity.AlarmHistoryDetail;
import com.sk.redsteel.module.alarm.mapper.AlarmHistoryDetailMapper;
import com.sk.redsteel.module.alarm.mapper.AlarmHistoryMapper;
import com.sk.redsteel.module.alarm.service.AlarmHistoryService;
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
}
