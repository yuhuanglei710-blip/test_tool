package com.testtool.workbench.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

/**
 * 工作记录 Excel 导出行。
 */
@Data
@ColumnWidth(25)
public class TaskLogExportVO {

    @ExcelProperty("日期")
    private String logDate;

    @ExcelProperty("工作内容")
    @ColumnWidth(60)
    private String content;

    @ExcelProperty("工时")
    private String hours;
}
