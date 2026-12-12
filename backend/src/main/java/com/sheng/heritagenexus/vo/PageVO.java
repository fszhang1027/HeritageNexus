package com.sheng.heritagenexus.vo;

import com.github.pagehelper.PageInfo;
import lombok.Data;

import java.util.List;
import java.util.function.Function;

@Data
public class PageVO<T> {

    private List<T> list;
    private long total;
    private int pageNum;
    private int pageSize;
    private int pages;

    public static <S, T> PageVO<T> convert(PageInfo<S> source, Function<S, T> convert) {
        return from(source, source.getList().stream().map(convert).toList());
    }

    public static <T> PageVO<T> from(PageInfo<T> pageInfo) {
        return from(pageInfo, pageInfo.getList());
    }

    private static <T> PageVO<T> from(PageInfo<?> pageInfo, List<T> list) {
        PageVO<T> vo = new PageVO<>();
        vo.setList(list);
        vo.setTotal(pageInfo.getTotal());
        vo.setPageNum(pageInfo.getPageNum());
        vo.setPageSize(pageInfo.getPageSize());
        vo.setPages(pageInfo.getPages());
        return vo;
    }
}
