package com.erp.common.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * 统一分页查询返回结果封装类
 * 用于标准化分页接口的返回格式，包含分页信息和数据列表
 * <p>
 * 主要功能：
 * - 封装总记录数（total）
 * - 封装总页数（pages）
 * - 封装当前页码（pageNum）
 * - 封装每页大小（pageSize）
 * - 封装数据列表（list）
 * <p>
 * 使用示例：
 * {@code R<PageResult<UserDTO>> result = R.ok(PageResult.of(total, pages, pageNum, pageSize, list));}
 *
 * @param <T> 分页数据类型
 * @author ERP Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 总记录数
     */
    private Long total;

    /**
     * 总页数
     */
    private Long pages;

    /**
     * 当前页码
     */
    private Integer pageNum;

    /**
     * 每页大小
     */
    private Integer pageSize;

    /**
     * 数据列表
     */
    private List<T> list;

    /**
     * 创建分页结果对象
     *
     * @param total    总记录数
     * @param pages    总页数
     * @param pageNum  当前页码
     * @param pageSize 每页大小
     * @param list     数据列表
     * @param <T>      数据类型
     * @return 分页结果对象
     */
    public static <T> PageResult<T> of(Long total, Long pages, Integer pageNum, Integer pageSize, List<T> list) {
        return PageResult.<T>builder()
                .total(total)
                .pages(pages)
                .pageNum(pageNum)
                .pageSize(pageSize)
                .list(list != null ? list : Collections.emptyList())
                .build();
    }

    /**
     * 创建空的分页结果对象
     *
     * @param pageNum  当前页码
     * @param pageSize 每页大小
     * @param <T>      数据类型
     * @return 空的分页结果对象
     */
    public static <T> PageResult<T> empty(Integer pageNum, Integer pageSize) {
        return PageResult.<T>builder()
                .total(0L)
                .pages(0L)
                .pageNum(pageNum)
                .pageSize(pageSize)
                .list(Collections.emptyList())
                .build();
    }
}
