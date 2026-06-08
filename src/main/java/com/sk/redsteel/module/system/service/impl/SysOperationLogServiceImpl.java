package com.sk.redsteel.module.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sk.redsteel.common.enums.ResultCode;
import com.sk.redsteel.common.exception.BusinessException;
import com.sk.redsteel.common.page.PageResult;
import com.sk.redsteel.module.system.dto.OperationLogQueryDTO;
import com.sk.redsteel.module.system.entity.SysOperationLog;
import com.sk.redsteel.module.system.mapper.SysOperationLogMapper;
import com.sk.redsteel.module.system.service.SysOperationLogService;
import com.sk.redsteel.module.system.vo.OperationLogVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 操作日志服务实现
 *
 * @author zzy
 */
@Service
@RequiredArgsConstructor
public class SysOperationLogServiceImpl implements SysOperationLogService {

    private final SysOperationLogMapper sysOperationLogMapper;

    @Override
    public PageResult<OperationLogVO> pageOperationLogs(OperationLogQueryDTO queryDTO) {
        Page<SysOperationLog> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());

        LambdaQueryWrapper<SysOperationLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(queryDTO.getUsername()), SysOperationLog::getUsername, queryDTO.getUsername())
                .like(StringUtils.hasText(queryDTO.getIp()), SysOperationLog::getIp, queryDTO.getIp())
                .like(StringUtils.hasText(queryDTO.getRequestUri()), SysOperationLog::getRequestUri, queryDTO.getRequestUri())
                .like(StringUtils.hasText(queryDTO.getModule()), SysOperationLog::getModule, queryDTO.getModule())
                .like(StringUtils.hasText(queryDTO.getOperationName()), SysOperationLog::getOperationName, queryDTO.getOperationName())
                .eq(StringUtils.hasText(queryDTO.getOperationType()), SysOperationLog::getOperationType, queryDTO.getOperationType())
                .eq(queryDTO.getStatus() != null, SysOperationLog::getStatus, queryDTO.getStatus())
                .ge(queryDTO.getStartTime() != null, SysOperationLog::getCreateTime, queryDTO.getStartTime())
                .le(queryDTO.getEndTime() != null, SysOperationLog::getCreateTime, queryDTO.getEndTime())
                .orderByDesc(SysOperationLog::getCreateTime);

        IPage<SysOperationLog> logPage = sysOperationLogMapper.selectPage(page, wrapper);
        IPage<OperationLogVO> voPage = logPage.convert(this::toVO);
        return PageResult.of(voPage);
    }

    @Override
    public void deleteOperationLog(Long id) {
        SysOperationLog operationLog = sysOperationLogMapper.selectById(id);
        if (operationLog == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "操作日志不存在");
        }
        sysOperationLogMapper.deleteById(id);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void saveOperationLog(SysOperationLog operationLog) {
        sysOperationLogMapper.insert(operationLog);
    }

    private OperationLogVO toVO(SysOperationLog operationLog) {
        OperationLogVO vo = new OperationLogVO();
        BeanUtils.copyProperties(operationLog, vo);
        return vo;
    }
}
