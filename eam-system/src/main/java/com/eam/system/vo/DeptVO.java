package com.eam.system.vo;

import lombok.Data;

import java.util.List;

/**
 * 部门树形响应VO
 */
@Data
public class DeptVO {

    private Long deptId;
    private Long parentId;
    private String deptName;
    private String leader;
    private String phone;
    private String email;
    private Integer orderNum;
    private String status;

    /** 子部门列表 */
    private List<DeptVO> children;
}
