package com.eam.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.eam.system.domain.BaseLocation;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 位置管理 Mapper 接口
 *
 * 【自定义方法说明】
 * 虽然 BaseMapper 提供了通用的 CRUD 方法，但有些特殊查询需要自定义：
 * - selectByParentId：查询某个父位置下的所有子位置（树形结构需要）
 *
 * 自定义方法对应的 SQL 写在 XML 文件中：
 * resources/mapper/BaseLocationMapper.xml
 */
@Mapper
public interface BaseLocationMapper extends BaseMapper<BaseLocation> {

    /**
     * 查询指定父位置下的所有子位置
     *
     * @param parentId 父位置ID
     * @return 子位置列表
     */
    List<BaseLocation> selectByParentId(Long parentId);
}
