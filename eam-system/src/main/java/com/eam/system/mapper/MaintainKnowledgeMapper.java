package com.eam.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eam.system.domain.MaintainKnowledge;
import org.apache.ibatis.annotations.Mapper;

/**
 * 维修知识库 Mapper 接口
 *
 * 知识库的查询主要是模糊搜索（按标题、故障类型、资产类别），
 * 可以通过 MyBatis Plus 的 LambdaQueryWrapper 实现，无需自定义 XML。
 */
@Mapper
public interface MaintainKnowledgeMapper extends BaseMapper<MaintainKnowledge> {
}
