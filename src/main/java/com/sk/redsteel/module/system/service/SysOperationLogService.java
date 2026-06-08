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

    PageResult<OperationLogVO> pageOperationLogs(OperationLogQueryDTO queryDTO);

    void deleteOperationLog(Long id);

    void saveOperationLog(SysOperationLog operationLog);
}
