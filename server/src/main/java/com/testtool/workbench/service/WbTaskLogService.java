package com.testtool.workbench.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.testtool.common.exception.ServiceException;
import com.testtool.common.security.SecurityUtils;
import com.testtool.workbench.domain.WbTaskLog;
import com.testtool.workbench.mapper.WbTaskLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.List;

/**
 * 工作记录服务。默认仅查看本人记录，支持按日期范围 / 任务 / 关键字检索。
 */
@Service
@RequiredArgsConstructor
public class WbTaskLogService {

    private final WbTaskLogMapper logMapper;

    public Page<WbTaskLog> page(Integer pageNum, Integer pageSize, Long taskId,
                                LocalDate startDate, LocalDate endDate, String keyword) {
        return logMapper.selectPage(new Page<>(pageNum, pageSize), buildWrapper(taskId, startDate, endDate, keyword));
    }

    public List<WbTaskLog> listForExport(Long taskId, LocalDate startDate, LocalDate endDate, String keyword) {
        return logMapper.selectList(buildWrapper(taskId, startDate, endDate, keyword));
    }

    private LambdaQueryWrapper<WbTaskLog> buildWrapper(Long taskId, LocalDate startDate,
                                                       LocalDate endDate, String keyword) {
        return Wrappers.<WbTaskLog>lambdaQuery()
                .eq(WbTaskLog::getCreateBy, SecurityUtils.getUserId())
                .eq(taskId != null, WbTaskLog::getTaskId, taskId)
                .ge(startDate != null, WbTaskLog::getLogDate, startDate)
                .le(endDate != null, WbTaskLog::getLogDate, endDate)
                .like(StringUtils.hasText(keyword), WbTaskLog::getContent, keyword)
                .orderByDesc(WbTaskLog::getLogDate)
                .orderByDesc(WbTaskLog::getId);
    }

    public Long create(WbTaskLog log) {
        log.setId(null);
        if (log.getLogDate() == null) {
            log.setLogDate(LocalDate.now());
        }
        logMapper.insert(log);
        return log.getId();
    }

    public void update(WbTaskLog log) {
        requireOwn(log.getId());
        logMapper.updateById(log);
    }

    public void delete(Long id) {
        requireOwn(id);
        logMapper.deleteById(id);
    }

    private void requireOwn(Long id) {
        WbTaskLog log = logMapper.selectById(id);
        if (log == null) {
            throw new ServiceException("记录不存在");
        }
        if (!SecurityUtils.getUserId().equals(log.getCreateBy()) && !SecurityUtils.isAdmin()) {
            throw new ServiceException(403, "只能操作本人的工作记录");
        }
    }
}
