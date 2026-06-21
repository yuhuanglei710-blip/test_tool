package com.testtool.quicklink.vo;

import lombok.Data;

/**
 * 账号出参。默认不含明文密码，需通过 reveal 接口单独获取并审计。
 */
@Data
public class QlAccountVO {

    private Long id;
    private Long linkId;
    private String username;
    private String remark;
    private Integer isShared;
    private Long sharedRoleId;

    /** 是否设置了密码 */
    private Boolean hasPassword;

    /** 当前用户是否可编辑（创建人或管理员） */
    private Boolean canEdit;
}
