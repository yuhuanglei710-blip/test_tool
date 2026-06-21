package com.testtool.common.util;

import com.alibaba.excel.EasyExcel;
import com.testtool.common.exception.ServiceException;
import jakarta.servlet.http.HttpServletResponse;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * EasyExcel 导出工具：将数据写入 HTTP 响应供前端下载。
 */
public final class ExcelUtils {

    private ExcelUtils() {
    }

    public static <T> void export(HttpServletResponse response, String fileName,
                                  String sheetName, Class<T> clazz, List<T> data) {
        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            String encoded = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replace("+", "%20");
            response.setHeader("Content-Disposition", "attachment;filename*=utf-8''" + encoded + ".xlsx");
            EasyExcel.write(response.getOutputStream(), clazz).sheet(sheetName).doWrite(data);
        } catch (Exception e) {
            throw new ServiceException("导出 Excel 失败：" + e.getMessage());
        }
    }
}
