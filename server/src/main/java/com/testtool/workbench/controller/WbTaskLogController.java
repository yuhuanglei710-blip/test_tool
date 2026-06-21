package com.testtool.workbench.controller;

import com.testtool.common.core.PageResult;
import com.testtool.common.core.R;
import com.testtool.common.util.ExcelUtils;
import com.testtool.workbench.domain.WbTaskLog;
import com.testtool.workbench.service.WbTaskLogService;
import com.testtool.workbench.vo.TaskLogExportVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 工作记录接口。
 */
@Tag(name = "工作台-工作记录")
@RestController
@RequestMapping("/workbench/log")
@RequiredArgsConstructor
public class WbTaskLogController {

    private final WbTaskLogService logService;

    @Operation(summary = "分页查询（按日期范围/任务/关键字）")
    @GetMapping("/page")
    public R<PageResult<WbTaskLog>> page(@RequestParam(defaultValue = "1") Integer pageNum,
                                         @RequestParam(defaultValue = "10") Integer pageSize,
                                         @RequestParam(required = false) Long taskId,
                                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
                                         @RequestParam(required = false) String keyword) {
        return R.ok(PageResult.of(logService.page(pageNum, pageSize, taskId, startDate, endDate, keyword)));
    }

    @Operation(summary = "新增")
    @PostMapping
    public R<Long> add(@Valid @RequestBody WbTaskLog log) {
        return R.ok(logService.create(log));
    }

    @Operation(summary = "修改")
    @PutMapping
    public R<Void> update(@RequestBody WbTaskLog log) {
        logService.update(log);
        return R.ok();
    }

    @Operation(summary = "删除")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        logService.delete(id);
        return R.ok();
    }

    @Operation(summary = "导出 Excel")
    @GetMapping("/export")
    public void export(HttpServletResponse response,
                       @RequestParam(required = false) Long taskId,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
                       @RequestParam(required = false) String keyword) {
        List<TaskLogExportVO> rows = logService.listForExport(taskId, startDate, endDate, keyword).stream()
                .map(l -> {
                    TaskLogExportVO vo = new TaskLogExportVO();
                    vo.setLogDate(l.getLogDate() == null ? "" : l.getLogDate().toString());
                    vo.setContent(l.getContent());
                    vo.setHours(l.getHours() == null ? "" : l.getHours().toString());
                    return vo;
                }).toList();
        ExcelUtils.export(response, "工作记录", "工作记录", TaskLogExportVO.class, rows);
    }
}
