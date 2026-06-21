package com.testtool.workbench.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.testtool.common.exception.ServiceException;
import com.testtool.common.security.SecurityUtils;
import com.testtool.workbench.domain.WbTask;
import com.testtool.workbench.mapper.WbTaskMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;

/**
 * 任务服务。支持「我的任务 / 全部任务」视图与按状态、项目筛选。
 */
@Service
@RequiredArgsConstructor
public class WbTaskService {

    private final WbTaskMapper taskMapper;

    public Page<WbTask> page(Integer pageNum, Integer pageSize, String status,
                             String project, String keyword, boolean onlyMine) {
        LambdaQueryWrapper<WbTask> qw = Wrappers.<WbTask>lambdaQuery()
                .eq(StringUtils.hasText(status), WbTask::getStatus, status)
                .eq(StringUtils.hasText(project), WbTask::getProject, project)
                .like(StringUtils.hasText(keyword), WbTask::getTitle, keyword)
                .eq(onlyMine, WbTask::getCreateBy, SecurityUtils.getUserId())
                .orderByDesc(WbTask::getId);
        return taskMapper.selectPage(new Page<>(pageNum, pageSize), qw);
    }

    public WbTask getById(Long id) {
        WbTask task = taskMapper.selectById(id);
        if (task == null) {
            throw new ServiceException("任务不存在");
        }
        return task;
    }

    public Long create(WbTask task) {
        task.setId(null);
        if (!StringUtils.hasText(task.getStatus())) {
            task.setStatus("todo");
        }
        if (task.getProgress() == null) {
            task.setProgress(0);
        }
        taskMapper.insert(task);
        return task.getId();
    }

    public void update(WbTask task) {
        getById(task.getId());
        taskMapper.updateById(task);
    }

    public void delete(Long id) {
        taskMapper.deleteById(id);
    }

    /** 我的任务简单统计：各状态数量 */
    public Map<String, Long> myStatusStat() {
        Long me = SecurityUtils.getUserId();
        List<WbTask> mine = taskMapper.selectList(
                Wrappers.<WbTask>lambdaQuery().eq(WbTask::getCreateBy, me));
        return Map.of(
                "total", (long) mine.size(),
                "todo", mine.stream().filter(t -> "todo".equals(t.getStatus())).count(),
                "doing", mine.stream().filter(t -> "doing".equals(t.getStatus())).count(),
                "done", mine.stream().filter(t -> "done".equals(t.getStatus())).count(),
                "blocked", mine.stream().filter(t -> "blocked".equals(t.getStatus())).count()
        );
    }

    public List<WbTask> listForExport(String status, String project, boolean onlyMine) {
        LambdaQueryWrapper<WbTask> qw = Wrappers.<WbTask>lambdaQuery()
                .eq(StringUtils.hasText(status), WbTask::getStatus, status)
                .eq(StringUtils.hasText(project), WbTask::getProject, project)
                .eq(onlyMine, WbTask::getCreateBy, SecurityUtils.getUserId())
                .orderByDesc(WbTask::getId);
        return taskMapper.selectList(qw);
    }
}
