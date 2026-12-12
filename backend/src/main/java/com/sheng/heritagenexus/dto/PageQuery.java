package com.sheng.heritagenexus.dto;

import lombok.Data;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;

@Data
public class PageQuery {
    @Min(value = 1, message = "页码必须大于零")
    private int pageNum = 1;

    @Min(value = 1, message = "每页至少一条记录")
    @Max(value = 100, message = "每页最多100条记录")
    private int pageSize = 10;
}
