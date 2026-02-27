package com.eam.system.dto;

import com.eam.common.core.PageQuery;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 供应商查询/新增/修改 DTO
 *
 * 【DTO 的命名约定回顾】
 * DTO = Data Transfer Object（数据传输对象）
 * 用于在 Controller 和 Service 之间传递数据。
 * 继承 PageQuery 后自动拥有 pageNum 和 pageSize 分页参数。
 *
 * 【DTO vs Entity 的区别】
 * - Entity：与数据库表一一对应，包含所有字段
 * - DTO：只包含业务需要的字段，可能比 Entity 少一些字段
 *   （如 delFlag、createBy 等不需要前端传入的字段）
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SupplierDTO extends PageQuery {

    /** 供应商ID（修改时传入） */
    private Long supplierId;

    /** 供应商编码 */
    private String supplierCode;

    /** 供应商名称（查询时支持模糊搜索） */
    private String supplierName;

    /** 供应商类型（查询条件/新增修改） */
    private String supplierType;

    /** 联系人 */
    private String contactPerson;

    /** 联系电话 */
    private String contactPhone;

    /** 联系邮箱 */
    private String contactEmail;

    /** 地址 */
    private String address;

    /** 信用等级 */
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

    /** 状态（查询条件） */
    private String status;

    /** 备注 */
    private String remark;
}
