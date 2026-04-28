package com.eam.system.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户响应VO
 * 不包含密码等敏感信息
 */
@Data
public class UserVO {

    private Long userId;
    private Long deptId;
    private String deptName;    // 部门名称（联表查询）
    private String username;
    private String nickname;
    private String email;
    private String phone;
    private String sex;
    private String avatar;
    private String status;
    private String remark;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /** 用户拥有的角色列表 */
    private List<RoleVO> roles;
}
