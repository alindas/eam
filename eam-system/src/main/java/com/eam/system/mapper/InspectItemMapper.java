package com.eam.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eam.system.domain.InspectItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 点检项目 Mapper接口
 */
@Mapper
public interface InspectItemMapper extends BaseMapper<InspectItem> {

    /**
     * 根据标准ID查询所有检查项（按排序号排序）
     *
     * @param standardId 标准ID
     * @return 检查项列表
     */
    List<InspectItem> selectByStandardId(@Param("standardId") Long standardId);
}
