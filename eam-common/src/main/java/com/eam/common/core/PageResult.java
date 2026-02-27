package com.eam.common.core;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 分页查询结果封装类
 *
 * 【分页的意义】
 * 当数据量很大时（如10万条资产记录），不可能一次性全部返回给前端。
 * 分页就是将数据分成若干页，每次只返回一页的数据。
 *
 * 前端需要知道的信息：
 * 1. 当前页的数据列表（rows）
 * 2. 总共有多少条数据（total）—— 用于计算总页数
 *
 * 返回格式示例：
 * {
 *   "code": 200,
 *   "msg": "操作成功",
 *   "data": {
 *     "total": 100,
 *     "rows": [ {用户1}, {用户2}, ... ]
 *   }
 * }
 *
 * @param <T> 列表中每条数据的类型
 */
@Data
public class PageResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 总记录数 */
    private long total;

    /** 当前页的数据列表 */
    private List<T> rows;

    /**
     * 构造方法
     *
     * @param total 总记录数
     * @param rows  当前页数据
     */
    public PageResult(long total, List<T> rows) {
        this.total = total;
        this.rows = rows;
    }

    /**
     * 静态工厂方法（推荐使用）
     * 用法：return PageResult.of(total, userList);
     */
    public static <T> PageResult<T> of(long total, List<T> rows) {
        return new PageResult<>(total, rows);
    }
}
