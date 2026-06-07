package com.sheng.heritagenexus.mapper;

import com.sheng.heritagenexus.entity.News;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/21 13:01
 */
@Mapper
public interface NewsMapper {

    int insert(News news);

    void updateById(News news);

    void deleteById(Integer id);

    News selectById(Integer id);

    List<News> selectAll(News news);

    void updateViews(Integer id);

    void deleteBatchByIds(List<Integer> ids);
}
