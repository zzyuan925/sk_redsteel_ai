package com.sk.redsteel.module.system.service;

import com.sk.redsteel.common.page.PageResult;
import com.sk.redsteel.module.system.dto.OperationLogQueryDTO;
import com.sk.redsteel.module.system.entity.SysOperationLog;
import com.sk.redsteel.module.system.vo.OperationLogVO;

/**
 * 操作日志服务
 *
 * @author zzy
 */
public interface SysOperationLogService {

    /**
     * 分页查询操作日志
     */
    PageResult<OperationLogVO> pageOperationLogs(OperationLogQueryDTO queryDTO);

    /**
     * 删除操作日志
     */
    void deleteOperationLog(Long id);

    /**
     * 保存操作日志
     */
    void saveOperationLog(SysOperationLog operationLog);
}
