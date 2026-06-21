package com.testtool.quicklink.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.testtool.common.exception.ServiceException;
import com.testtool.common.security.SecurityUtils;
import com.testtool.common.util.AesUtils;
import com.testtool.quicklink.domain.QlAccount;
import com.testtool.quicklink.dto.QlAccountDTO;
import com.testtool.quicklink.mapper.QlAccountMapper;
import com.testtool.quicklink.vo.QlAccountVO;
import com.testtool.system.mapper.SysRoleMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 账号密码服务。核心：可见范围控制 + 密码 AES 加解密 + 查看审计。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QlAccountService {

    private final QlAccountMapper accountMapper;
    private final SysRoleMapper roleMapper;
    private final AesUtils aesUtils;

    /** 查询某链接下当前用户可见的账号（不含明文密码） */
    public List<QlAccountVO> listVisibleByLink(Long linkId) {
        List<QlAccount> all = accountMapper.selectList(
                Wrappers.<QlAccount>lambdaQuery().eq(QlAccount::getLinkId, linkId));
        Long me = SecurityUtils.getUserId();
        Set<Long> myRoleIds = new HashSet<>(roleMapper.selectRoleIdsByUserId(me));
        return all.stream()
                .filter(a -> canView(a, me, myRoleIds))
                .map(a -> toVO(a, me))
                .toList();
    }

    /** 新增账号 */
    public Long create(QlAccountDTO dto) {
        QlAccount entity = new QlAccount();
        entity.setLinkId(dto.getLinkId());
        entity.setUsername(dto.getUsername());
        entity.setRemark(dto.getRemark());
        entity.setIsShared(dto.getIsShared() == null ? 0 : dto.getIsShared());
        entity.setSharedRoleId(dto.getSharedRoleId());
        entity.setPasswordEncrypted(
                StringUtils.hasText(dto.getPassword()) ? aesUtils.encrypt(dto.getPassword()) : null);
        accountMapper.insert(entity);
        return entity.getId();
    }

    /** 修改账号（仅创建人或管理员） */
    public void update(QlAccountDTO dto) {
        QlAccount entity = requireEditable(dto.getId());
        entity.setUsername(dto.getUsername());
        entity.setRemark(dto.getRemark());
        entity.setIsShared(dto.getIsShared() == null ? 0 : dto.getIsShared());
        entity.setSharedRoleId(dto.getSharedRoleId());
        // 密码为空表示不修改
        if (StringUtils.hasText(dto.getPassword())) {
            entity.setPasswordEncrypted(aesUtils.encrypt(dto.getPassword()));
        }
        accountMapper.updateById(entity);
    }

    /** 删除账号（仅创建人或管理员） */
    public void delete(Long id) {
        requireEditable(id);
        accountMapper.deleteById(id);
    }

    /**
     * 查看/复制密码：解密返回，并记审计日志。
     * 仅在用户对该账号可见时允许。
     */
    public String revealPassword(Long id) {
        QlAccount account = accountMapper.selectById(id);
        if (account == null) {
            throw new ServiceException("账号不存在");
        }
        Long me = SecurityUtils.getUserId();
        Set<Long> myRoleIds = new HashSet<>(roleMapper.selectRoleIdsByUserId(me));
        if (!canView(account, me, myRoleIds)) {
            throw new ServiceException(403, "无权查看该账号密码");
        }
        // 审计：谁在何时查看/复制了哪个账号密码
        log.info("[账密审计] user={}({}) 查看账号密码 accountId={} username={}",
                SecurityUtils.getUsername(), me, id, account.getUsername());
        return StringUtils.hasText(account.getPasswordEncrypted())
                ? aesUtils.decrypt(account.getPasswordEncrypted()) : "";
    }

    // ---- 可见性 / 权限 ----

    private boolean canView(QlAccount a, Long me, Set<Long> myRoleIds) {
        if (SecurityUtils.isAdmin()) {
            return true;
        }
        if (me.equals(a.getCreateBy())) {
            return true;
        }
        if (a.getIsShared() != null && a.getIsShared() == 1) {
            // 全团队共享
            if (a.getSharedRoleId() == null) {
                return true;
            }
            // 共享给我拥有的某个角色
            return myRoleIds.contains(a.getSharedRoleId());
        }
        return false;
    }

    private boolean canEdit(QlAccount a, Long me) {
        return SecurityUtils.isAdmin() || me.equals(a.getCreateBy());
    }

    private QlAccount requireEditable(Long id) {
        QlAccount account = accountMapper.selectById(id);
        if (account == null) {
            throw new ServiceException("账号不存在");
        }
        if (!canEdit(account, SecurityUtils.getUserId())) {
            throw new ServiceException(403, "只能修改自己创建的账号");
        }
        return account;
    }

    private QlAccountVO toVO(QlAccount a, Long me) {
        QlAccountVO vo = new QlAccountVO();
        vo.setId(a.getId());
        vo.setLinkId(a.getLinkId());
        vo.setUsername(a.getUsername());
        vo.setRemark(a.getRemark());
        vo.setIsShared(a.getIsShared());
        vo.setSharedRoleId(a.getSharedRoleId());
        vo.setHasPassword(StringUtils.hasText(a.getPasswordEncrypted()));
        vo.setCanEdit(canEdit(a, me));
        return vo;
    }
}
