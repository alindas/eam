package com.eam.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.eam.common.core.PageResult;
import com.eam.system.domain.InspectItem;
import com.eam.system.domain.InspectStandard;
import com.eam.system.dto.InspectStandardDTO;

import java.util.List;

/**
 * 点检标准 Service接口
 *
 * 点检标准管理包含两层操作：
 * 1. 标准本身的CRUD
 * 2. 标准下检查项（InspectItem）的管理
 */
public interface IInspectStandardService extends IService<InspectStandard> {

    /** 分页查询标准列表 */
    PageResult<InspectStandard> selectStandardPage(InspectStandardDTO dto);

    /** 根据ID查询标准（含检查项列表） */
    InspectStandard selectStandardById(Long standardId);

    /** 查询标准下的所有检查项 */
    List<InspectItem> selectItemsByStandardId(Long standardId);

    /** 新增标准 */
    void addStandard(InspectStandardDTO dto);

    /** 修改标准 */
    void updateStandard(InspectStandardDTO dto);

    /** 删除标准 */
    void deleteStandard(Long standardId);

    /** 新增检查项 */
    void addItem(InspectItem item);

    /** 修改检查项 */
    void updateItem(InspectItem item);

    /** 删除检查项 */
    void deleteItem(Long itemId);
}
