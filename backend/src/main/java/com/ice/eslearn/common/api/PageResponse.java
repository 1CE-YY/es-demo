package com.ice.eslearn.common.api;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 分页响应结构
 *
 * @param <T> 数据类型
 * @author Ice
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageResponse<T> {

    /**
     * 当前页码（从1开始）
     */
    private Integer pageNum;

    /**
     * 每页大小
     */
    private Integer pageSize;

    /**
     * 总记录数
     */
    private Long total;

    /**
     * 总页数
     */
    private Integer totalPages;

    /**
     * 数据列表
     */
    private List<T> records;

    /**
     * 创建分页响应
     */
    public static <T> PageResponse<T> of(Integer pageNum, Integer pageSize, Long total, List<T> records) {
        int totalPages = (int) Math.ceil((double) total / pageSize);
        return PageResponse.<T>builder()
            .pageNum(pageNum)
            .pageSize(pageSize)
            .total(total)
            .totalPages(totalPages)
            .records(records)
            .build();
    }
}
