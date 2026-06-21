package com.testtool.workbench.controller;

import com.testtool.common.core.PageResult;
import com.testtool.common.core.R;
import com.testtool.common.util.ExcelUtils;
import com.testtool.workbench.domain.WbTask;
import com.testtool.workbench.service.WbTaskService;
import com.testtool.workbench.vo.TaskExportVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 任务接口。
 */
@Tag(name = "工作台-任务")
@RestController
@RequestMapping("/workbench/task")
@RequiredArgsConstructor
public class WbTaskController {

    private final WbTaskService taskService;

    @Operation(summary = "分页查询")
    @GetMapping("/page")
    public R<PageResult<WbTask>> page(@RequestParam(defaultValue = "1") Integer pageNum,
                                      @RequestParam(defaultValue = "10") Integer pageSize,
                                      @RequestParam(required = false) String status,
                                      @RequestParam(required = false) String project,
                                      @RequestParam(required = false) String keyword,
                                      @RequestParam(defaultValue = "true") boolean onlyMine) {
        return R.ok(PageResult.of(taskService.page(pageNum, pageSize, status, project, keyword, onlyMine)));
    }

    @Operation(summary = "我的任务状态统计")
    @GetMapping("/stat")
    public R<Map<String, Long>> stat() {
        return R.ok(taskService.myStatusStat());
    }

    @Operation(summary = "详情")
    @GetMapping("/{id}")
    public R<WbTask> get(@PathVariable Long id) {
        return R.ok(taskService.getById(id));
    }

    @Operation(summary = "新增")
    @PostMapping
    public R<Long> add(@Valid @RequestBody WbTask task) {
        return R.ok(taskService.create(task));
    }

    @Operation(summary = "修改")
    @PutMapping
    public R<Void> update(@RequestBody WbTask task) {
        taskService.update(task);
        return R.ok();
    }

    @Operation(summary = "删除")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        taskService.delete(id);
        return R.ok();
    }

    @Operation(summary = "导出 Excel")
    @GetMapping("/export")
    public void export(HttpServletResponse response,
                       @RequestParam(required = false) String status,
                       @RequestParam(required = false) String project,
                       @RequestParam(defaultValue = "true") boolean onlyMine) {
        List<TaskExportVO> rows = taskService.listForExport(status, project, onlyMine).stream()
                .map(t -> {
                    TaskExportVO vo = new TaskExportVO();
                    BeanUtils.copyProperties(t, vo);
                    vo.setDeadline(t.getDeadline() == null ? "" : t.getDeadline().toString());
                    return vo;
                }).toList();
        ExcelUtils.export(response, "任务列表", "任务", TaskExportVO.class, rows);
    }
}
