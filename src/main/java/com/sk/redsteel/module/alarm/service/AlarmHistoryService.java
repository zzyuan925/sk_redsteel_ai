package com.sk.redsteel.module.alarm.service;

import com.sk.redsteel.common.page.PageResult;
import com.sk.redsteel.module.alarm.dto.AlarmHistoryCreateDTO;
import com.sk.redsteel.module.alarm.dto.AlarmHistoryQueryDTO;
import com.sk.redsteel.module.alarm.vo.AlarmHistoryDetailVO;
import com.sk.redsteel.module.alarm.vo.AlarmHistoryVO;

/**
 * 告警历史服务
 *
 * @author zzy
 */
public interface AlarmHistoryService {

    /**
     * 分页查询告警历史
     */
    PageResult<AlarmHistoryVO> pageHistories(AlarmHistoryQueryDTO queryDTO);

    /**
     * 新增告警历史
     */
    Long createHistory(AlarmHistoryCreateDTO createDTO);

    /**
     * 查询告警历史详情
     */
    AlarmHistoryDetailVO getHistoryDetail(Long id);

    /**
     * 删除告警历史
     */
    void deleteHistory(Long id);
}
