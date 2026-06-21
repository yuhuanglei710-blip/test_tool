package com.testtool.workbench.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

/**
 * 任务 Excel 导出行。
 */
@Data
@ColumnWidth(20)
public class TaskExportVO {

    @ExcelProperty("标题")
    private String title;

    @ExcelProperty("项目")
    private String project;

    @ExcelProperty("优先级")
    private String priority;

    @ExcelProperty("状态")
    private String status;

    @ExcelProperty("进度(%)")
    private Integer progress;

    @ExcelProperty("截止日期")
    private String deadline;
}
