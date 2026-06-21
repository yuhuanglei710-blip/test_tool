package com.testtool.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.testtool.system.domain.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SysRoleMapper extends BaseMapper<SysRole> {

    /** 查询某用户拥有的角色 key 集合 */
    @Select("""
            SELECT r.role_key FROM sys_role r
            JOIN sys_user_role ur ON ur.role_id = r.id
            WHERE ur.user_id = #{userId} AND r.status = '0' AND r.del_flag = 0
            """)
    List<String> selectRoleKeysByUserId(Long userId);

    /** 查询某用户拥有的角色 ID 集合（用于账密共享范围判定） */
    @Select("""
            SELECT ur.role_id FROM sys_user_role ur
            WHERE ur.user_id = #{userId}
            """)
    List<Long> selectRoleIdsByUserId(Long userId);
}
