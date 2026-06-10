package com.sk.redsteel.module.home.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.sk.redsteel.module.alarm.entity.AlarmHistory;
import com.sk.redsteel.module.alarm.entity.AlarmHistoryDetail;
import com.sk.redsteel.module.alarm.mapper.AlarmHistoryDetailMapper;
import com.sk.redsteel.module.alarm.mapper.AlarmHistoryMapper;
import com.sk.redsteel.module.alarm.vo.AlarmHistoryVO;
import com.sk.redsteel.module.device.entity.SysCamera;
import com.sk.redsteel.module.device.mapper.SysCameraMapper;
import com.sk.redsteel.module.home.service.HomeService;
import com.sk.redsteel.module.home.vo.HomeCameraImageVO;
import com.sk.redsteel.module.home.vo.HomeLatestDetectionVO;
import com.sk.redsteel.module.home.vo.HomeStatisticItemVO;
import com.sk.redsteel.module.home.vo.HomeStatisticsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 首页服务实现
 *
 * @author zzy
 */
@Service
@RequiredArgsConstructor
public class HomeServiceImpl implements HomeService {

    private static final String[] MONTH_LABELS = {
            "1月", "2月", "3月", "4月", "5月", "6月",
            "7月", "8月", "9月", "10月", "11月", "12月"
    };

    private final AlarmHistoryMapper alarmHistoryMapper;

    private final AlarmHistoryDetailMapper alarmHistoryDetailMapper;

    private final SysCameraMapper sysCameraMapper;

    @Override
    public HomeLatestDetectionVO getLatestDetection() {
        AlarmHistory latestHistory = alarmHistoryMapper.selectOne(
                new LambdaQueryWrapper<AlarmHistory>()
                        .orderByDesc(AlarmHistory::getCreateTime)
                        .orderByDesc(AlarmHistory::getId)
                        .last("LIMIT 1")
        );

        HomeLatestDetectionVO vo = new HomeLatestDetectionVO();
        if (latestHistory == null) {
            vo.setCameraImages(List.of());
            return vo;
        }

        vo.setLatestRecord(toHistoryVO(latestHistory));
        vo.setCameraImages(listLatestCameraImages(latestHistory.getId()));
        return vo;
    }

    @Override
    public HomeStatisticsVO getStatistics() {
        HomeStatisticsVO vo = new HomeStatisticsVO();
        vo.setWeek(buildWeekStatistics());
        vo.setMonth(buildMonthStatistics());
        return vo;
    }

    private List<HomeCameraImageVO> listLatestCameraImages(Long historyId) {
        List<AlarmHistoryDetail> details = alarmHistoryDetailMapper.selectList(
                new LambdaQueryWrapper<AlarmHistoryDetail>()
                        .eq(AlarmHistoryDetail::getHistoryId, historyId)
                        .orderByDesc(AlarmHistoryDetail::getCreateTime)
                        .orderByDesc(AlarmHistoryDetail::getId)
        );

        if (details.isEmpty()) {
            return List.of();
        }

        Map<Long, AlarmHistoryDetail> latestDetailMap = new LinkedHashMap<>();
        for (AlarmHistoryDetail detail : details) {
            latestDetailMap.putIfAbsent(detail.getCameraId(), detail);
        }

        Map<Long, SysCamera> cameraMap = getCameraMap(new ArrayList<>(latestDetailMap.keySet()));

        return latestDetailMap.values().stream()
                .map(detail -> toCameraImageVO(detail, cameraMap.get(detail.getCameraId())))
                .sorted((left, right) -> Long.compare(
                        left.getCameraId() == null ? Long.MAX_VALUE : left.getCameraId(),
                        right.getCameraId() == null ? Long.MAX_VALUE : right.getCameraId()
                ))
                .toList();
    }

    private List<HomeStatisticItemVO> buildWeekStatistics() {
        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusDays(6);

        Map<Integer, Integer> countMap = queryGroupedDefectCount(
                "DATEDIFF(DATE(create_time), '" + startDate + "') + 1",
                "DATEDIFF(DATE(create_time), '" + startDate + "') + 1 AS stat_index",
                startDate.atStartOfDay(),
                today.plusDays(1).atStartOfDay()
        );

        List<HomeStatisticItemVO> result = new ArrayList<>();
        for (int i = 1; i <= 7; i++) {
            result.add(new HomeStatisticItemVO(startDate.plusDays(i - 1).toString(), i, countMap.getOrDefault(i, 0)));
        }
        return result;
    }

    private List<HomeStatisticItemVO> buildMonthStatistics() {
        LocalDate today = LocalDate.now();
        LocalDate yearStart = LocalDate.of(today.getYear(), Month.JANUARY, 1);
        LocalDate nextYearStart = yearStart.plusYears(1);

        Map<Integer, Integer> countMap = queryGroupedDefectCount(
                "MONTH(create_time)",
                "MONTH(create_time) AS stat_index",
                yearStart.atStartOfDay(),
                nextYearStart.atStartOfDay()
        );

        List<HomeStatisticItemVO> result = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            result.add(new HomeStatisticItemVO(MONTH_LABELS[i - 1], i, countMap.getOrDefault(i, 0)));
        }
        return result;
    }

    private Map<Integer, Integer> queryGroupedDefectCount(String groupByExpression,
                                                          String selectExpression,
                                                          LocalDateTime startTime,
                                                          LocalDateTime endTime) {
        QueryWrapper<AlarmHistory> wrapper = new QueryWrapper<>();
        wrapper.select(selectExpression, "COALESCE(SUM(defect_count), 0) AS defect_count")
                .ge("create_time", startTime)
                .lt("create_time", endTime)
                .groupBy(groupByExpression);

        return alarmHistoryMapper.selectMaps(wrapper).stream()
                .collect(Collectors.toMap(
                        item -> toInteger(item.get("stat_index")),
                        item -> toInteger(item.get("defect_count")),
                        (oldValue, newValue) -> newValue
                ));
    }

    private Map<Long, SysCamera> getCameraMap(List<Long> cameraIds) {
        List<Long> validCameraIds = cameraIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        if (validCameraIds.isEmpty()) {
            return Collections.emptyMap();
        }

        return sysCameraMapper.selectBatchIds(validCameraIds).stream()
                .collect(Collectors.toMap(SysCamera::getId, Function.identity()));
    }

    private HomeCameraImageVO toCameraImageVO(AlarmHistoryDetail detail, SysCamera camera) {
        HomeCameraImageVO vo = new HomeCameraImageVO();
        vo.setDetailId(detail.getId());
        vo.setCameraId(detail.getCameraId());
        vo.setDefectCount(detail.getDefectCount());
        vo.setDefectPosition(detail.getDefectPosition());
        vo.setImageUrl(detail.getImageUrl());
        vo.setCreateTime(detail.getCreateTime());

        if (camera != null) {
            vo.setCameraName(camera.getName());
            vo.setCameraCode(camera.getCode());
            vo.setCameraIp(camera.getIp());
        }

        return vo;
    }

    private AlarmHistoryVO toHistoryVO(AlarmHistory history) {
        AlarmHistoryVO vo = new AlarmHistoryVO();
        BeanUtils.copyProperties(history, vo);
        return vo;
    }

    private Integer toInteger(Object value) {
        if (value == null) {
            return 0;
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        return Integer.parseInt(value.toString());
    }
}
