package com.testtool.quicklink.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 账号新增/编辑入参。password 为明文，保存时由服务端 AES 加密。
 */
@Data
public class QlAccountDTO {

    private Long id;

    @NotNull(message = "linkId 不能为空")
    private Long linkId;

    private String username;

    /** 明文密码；编辑时为空表示不修改密码 */
    private String password;

    private String remark;

    /** 0 仅本人可见，1 共享 */
    private Integer isShared = 0;

    /** 共享给的角色ID，为空且 isShared=1 表示全团队 */
    private Long sharedRoleId;
}
