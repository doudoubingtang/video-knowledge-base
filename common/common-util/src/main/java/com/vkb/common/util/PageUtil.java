package com.vkb.common.util;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 分页结果
 */
@Data
public class PageResult<T> implements Serializable {

    private long total;
    private long page;
    private long pageSize;
    private long totalPages;
    private List<T> records;

    public static <T> PageResult<T> of(long total, long page, long pageSize, List<T> records) {
        PageResult<T> result = new PageResult<>();
        result.setTotal(total);
        result.setPage(page);
        result.setPageSize(pageSize);
        result.setTotalPages((total + pageSize - 1) / pageSize);
        result.setRecords(records);
        return result;
    }

    public static <T> PageResult<T> empty(long page, long pageSize) {
        return of(0, page, pageSize, List.of());
    }
}
