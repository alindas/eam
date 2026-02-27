package com.eam.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eam.system.domain.BaseSparePart;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 备件管理 Mapper 接口
 *
 * 【自定义方法说明】
 * selectLowStockParts：查询库存低于最低库存的备件
 * 这是预警功能的核心查询，用于检测哪些备件需要补货。
 */
@Mapper
public interface BaseSparePartMapper extends BaseMapper<BaseSparePart> {

    /**
     * 查询库存不足的备件（库存数量 < 最低库存量）
     * 用于"库存不足预警"功能
     *
     * @return 库存不足的备件列表
     */
    List<BaseSparePart> selectLowStockParts();
}
