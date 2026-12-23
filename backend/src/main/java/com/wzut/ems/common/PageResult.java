package com.wzut.ems.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 分页返回结构，配合 {@link Result} 使用。
 *
 * @param <T> 列表元素类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "分页数据")
public class PageResult<T> {

    /** 当前页码（从 1 开始） */
    @Schema(description = "当前页码", example = "1")
    private Long page;

    /** 每页条数 */
    @Schema(description = "每页条数", example = "10")
    private Long size;

    /** 总记录数 */
    @Schema(description = "总记录数", example = "100")
    private Long total;

    /** 当前页数据 */
    @Schema(description = "当前页数据")
    private List<T> records;

    public static <T> PageResult<T> of(Long page, Long size, Long total, List<T> records) {
        return new PageResult<>(page, size, total, records);
    }
}
