package com.eam.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.eam.common.core.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 供应商实体类 - 对应数据库中的 base_supplier 表
 *
 * 【供应商管理的作用】
 * 记录企业所有的设备供应商、配件供应商和服务供应商的详细信息。
 * 在资产采购、备件采购、设备维修外包等场景中需要关联供应商信息。
 * 好的供应商管理可以帮助企业：
 * - 快速查找供应商联系方式
 * - 评估供应商信用等级
 * - 追踪合作历史
 *
 * 【实体继承关系】
 * BaseSupplier → extends BaseEntity → 自动拥有 createBy, createTime, updateBy, updateTime, remark, delFlag
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("base_supplier")
public class BaseSupplier extends BaseEntity {

    /**
     * 供应商ID（主键，数据库自增）
     *
     * 【@TableId 注解回顾】
     * value = "supplier_id"：对应数据库字段名
     * type = IdType.AUTO：使用数据库的自增策略
     */
    @TableId(value = "supplier_id", type = IdType.AUTO)
    private Long supplierId;

    /** 供应商编码（唯一，如 SUP-0001） */
    private String supplierCode;

    /** 供应商名称 */
    private String supplierName;

    /** 供应商类型（1设备供应商 2配件供应商 3服务供应商，关联字典 supplier_type） */
    private String supplierType;

    /** 联系人 */
    private String contactPerson;

    /** 联系电话 */
    private String contactPhone;

    /** 联系邮箱 */
    private String contactEmail;

    /** 地址 */
    private String address;

    /** 信用等级（A优秀 B良好 C一般 D较差） */
    private String creditLevel;

    /** 合作开始日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate cooperationStart;

    /** 合作结束日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate cooperationEnd;

    /** 开户银行 */
    private String bankName;

    /** 银行账号 */
    private String bankAccount;

    /** 营业执照号 */
    private String businessLicense;

    /**
     * 状态（0正常 1停用）
     *
     * 【状态字段的设计惯例】
     * 几乎所有管理系统都会有状态字段，用于"逻辑停用"而非删除。
     * 停用的供应商不会出现在下拉选择列表中，但历史数据不受影响。
     */
    private String status;
}
