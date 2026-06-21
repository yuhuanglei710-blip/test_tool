package com.testtool.workbench.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.testtool.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 工作台任务。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wb_task")
public class WbTask extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String project;

    /** 优先级 0低 1中 2高 */
    private String priority;

    /** todo/doing/done/blocked */
    private String status;

    /** 进度百分比 0-100 */
    private Integer progress;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate deadline;

    private String description;

    /** 关联外部链接（JSON 字符串，如 Jira/用例地址） */
    private String refLinks;
}
