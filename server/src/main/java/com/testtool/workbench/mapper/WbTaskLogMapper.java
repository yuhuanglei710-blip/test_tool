package com.testtool.workbench.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.testtool.workbench.domain.WbTaskLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface WbTaskLogMapper extends BaseMapper<WbTaskLog> {
}
