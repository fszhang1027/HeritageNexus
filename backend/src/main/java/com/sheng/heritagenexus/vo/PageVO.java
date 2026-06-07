package com.sheng.heritagenexus.vo;

import com.github.pagehelper.PageInfo;
import lombok.Data;

import java.util.List;

@Data
public class PageVO<T> {

    private List<T> list;
    private long total;
    private int pageNum;
    private int pageSize;
    private int pages;

    public static <T> PageVO<T> from(PageInfo<T> pageInfo) {
        PageVO<T> vo = new PageVO<>();
        vo.setList(pageInfo.getList());
        vo.setTotal(pageInfo.getTotal());
        vo.setPageNum(pageInfo.getPageNum());
        vo.setPageSize(pageInfo.getPageSize());
        vo.setPages(pageInfo.getPages());
        return vo;
    }
}
