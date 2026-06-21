package com.testtool.quicklink.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.testtool.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

/**
 * 快捷链接。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ql_link")
public class QlLink extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String url;

    private String category;

    private String icon;

    private String remark;

    private Integer sort;

    /** 是否置顶 1是 0否 */
    private Integer isTop;

    /** 关联账号（非表字段，详情时填充） */
    @TableField(exist = false)
    private List<QlAccount> accounts = new ArrayList<>();
}
