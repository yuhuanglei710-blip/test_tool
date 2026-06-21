package com.testtool.common.core;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 分页返回结构，前端表格统一消费 rows + total。
 */
@Data
public class PageResult<T> implements Serializable {

    private List<T> rows;
    private long total;

    public static <T> PageResult<T> of(IPage<T> page) {
        PageResult<T> result = new PageResult<>();
        result.setRows(page.getRecords());
        result.setTotal(page.getTotal());
        return result;
    }

    public static <T> PageResult<T> of(List<T> rows, long total) {
        PageResult<T> result = new PageResult<>();
        result.setRows(rows);
        result.setTotal(total);
        return result;
    }
}
