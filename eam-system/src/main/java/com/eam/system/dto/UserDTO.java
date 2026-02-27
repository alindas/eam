package com.eam.system.dto;

import com.eam.common.core.PageQuery;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 用户请求DTO（新增/修改用户时使用）
 *
 * 继承PageQuery获得分页参数（pageNum, pageSize），
 * 这样在列表查询时也可以复用这个DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class UserDTO extends PageQuery {

    /** 用户ID（修改时必传，新增时不传） */
    private Long userId;

    /** 部门ID */
    private Long deptId;

    @NotBlank(message = "用户名不能为空")
    @Size(min = 2, max = 20, message = "用户名长度必须在2到20之间")
    private String username;

    /** 密码（新增时必传，修改时可不传） */
    private String password;

    /** 昵称 */
    private String nickname;

    /** 邮箱 */
    private String email;

    /** 手机号 */
    private String phone;

    /** 性别 */
    private String sex;

    /** 状态 */
    private String status;

    /** 角色ID列表（分配角色时使用） */
    private List<Long> roleIds;

    /** 备注 */
    private String remark;
}
