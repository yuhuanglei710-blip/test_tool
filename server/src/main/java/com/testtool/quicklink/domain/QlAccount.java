package com.testtool.quicklink.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.testtool.common.core.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 链接关联账号。密码以 AES 密文存储于 passwordEncrypted。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ql_account")
public class QlAccount extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long linkId;

    private String username;

    /** 密码密文（AES）。出参时按权限决定是否解密。 */
    private String passwordEncrypted;

    private String remark;

    /** 0 仅本人可见，1 共享 */
    private Integer isShared;

    /** 共享给的角色ID，为空表示全团队可见 */
    private Long sharedRoleId;
}
