package com.testtool.workbench.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.testtool.workbench.domain.WbTask;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface WbTaskMapper extends BaseMapper<WbTask> {
}
