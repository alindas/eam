package com.eam.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eam.system.domain.InspectRecordItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 点检记录明细 Mapper接口
 */
@Mapper
public interface InspectRecordItemMapper extends BaseMapper<InspectRecordItem> {

    /**
     * 根据记录ID查询所有明细
     *
     * @param recordId 记录ID
     * @return 明细列表
     */
    List<InspectRecordItem> selectByRecordId(@Param("recordId") Long recordId);
}
