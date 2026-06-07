package com.sheng.heritagenexus.mapper;

import com.sheng.heritagenexus.entity.Carousel;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/21 11:45
 */
@Mapper
public interface CarouselMapper {
    int insert(Carousel carousel);

    void updateById(Carousel carousel);

    void deleteById(Integer id);

    Carousel selectById(Integer id);

    List<Carousel> selectAll(Carousel carousel);

    void deleteBatchByIds(List<Integer> ids);
}
