package com.testtool.workbench.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.testtool.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 工作记录（日报式）。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wb_task_log")
public class WbTaskLog extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 关联任务（可空，纯日报） */
    private Long taskId;

    private String content;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate logDate;

    /** 工时（可选） */
    private BigDecimal hours;
}
