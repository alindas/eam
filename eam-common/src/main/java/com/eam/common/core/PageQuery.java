package com.eam.common.core;

import lombok.Data;

/**
 * 分页查询参数基类
 *
 * 【说明】
 * 前端发送分页请求时，需要传递两个参数：
 * 1. pageNum - 要查询第几页（从1开始）
 * 2. pageSize - 每页显示多少条
 *
 * 其他查询DTO可以继承这个类，自动获得分页参数。
 * 例如：
 * public class UserQueryDTO extends PageQuery {
 *     private String username; // 用户名（模糊查询）
 * }
 *
 * 前端请求示例：GET /api/system/user/list?pageNum=1&pageSize=10&username=admin
 */
@Data
public class PageQuery {

    /** 当前页码，默认第1页 */
    private Integer pageNum = 1;

    /** 每页显示条数，默认10条 */
    private Integer pageSize = 10;
}
