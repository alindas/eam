package com.eam.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eam.common.core.PageResult;
import com.eam.system.domain.SysDictType;
import com.eam.system.domain.SysDictData;
import com.eam.system.dto.DictTypeDTO;
import com.eam.system.dto.DictDataDTO;

import java.util.List;

/**
 * 字典管理 Service接口
 */
public interface ISysDictService extends IService<SysDictType> {

    // ===== 字典类型相关 =====

    PageResult<SysDictType> selectDictTypePage(DictTypeDTO dictTypeDTO);

    void addDictType(DictTypeDTO dictTypeDTO);

    void updateDictType(DictTypeDTO dictTypeDTO);

    void deleteDictType(Long dictId);

    // ===== 字典数据相关 =====

    /**
     * 根据字典类型编码查询字典数据列表
     * 这是最常用的方法，前端通过dictType获取下拉选项
     *
     * @param dictType 字典类型编码
     * @return 字典数据列表
     */
    List<SysDictData> selectDictDataByType(String dictType);

    void addDictData(DictDataDTO dictDataDTO);

    void updateDictData(DictDataDTO dictDataDTO);

    void deleteDictData(Long dictCode);
}
