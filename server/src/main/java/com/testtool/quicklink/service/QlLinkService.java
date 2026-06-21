package com.testtool.quicklink.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.testtool.common.exception.ServiceException;
import com.testtool.quicklink.domain.QlLink;
import com.testtool.quicklink.mapper.QlLinkMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 快捷链接服务。链接为团队共享目录，账密的可见性单独在 {@link QlAccountService} 控制。
 */
@Service
@RequiredArgsConstructor
public class QlLinkService {

    private final QlLinkMapper linkMapper;

    /** 分页查询链接 */
    public Page<QlLink> page(Integer pageNum, Integer pageSize, String name, String category) {
        LambdaQueryWrapper<QlLink> qw = Wrappers.<QlLink>lambdaQuery()
                .like(StringUtils.hasText(name), QlLink::getName, name)
                .eq(StringUtils.hasText(category), QlLink::getCategory, category)
                .orderByDesc(QlLink::getIsTop)
                .orderByAsc(QlLink::getSort)
                .orderByDesc(QlLink::getId);
        return linkMapper.selectPage(new Page<>(pageNum, pageSize), qw);
    }

    /** 全部链接（用于首页快捷面板按分类分组展示） */
    public List<QlLink> listAll() {
        return linkMapper.selectList(Wrappers.<QlLink>lambdaQuery()
                .orderByDesc(QlLink::getIsTop)
                .orderByAsc(QlLink::getSort)
                .orderByDesc(QlLink::getId));
    }

    public QlLink getById(Long id) {
        QlLink link = linkMapper.selectById(id);
        if (link == null) {
            throw new ServiceException("链接不存在");
        }
        return link;
    }

    public Long create(QlLink link) {
        link.setId(null);
        linkMapper.insert(link);
        return link.getId();
    }

    public void update(QlLink link) {
        getById(link.getId());
        linkMapper.updateById(link);
    }

    public void delete(Long id) {
        linkMapper.deleteById(id);
    }
}
