package com.sheng.heritagenexus.service;

import com.sheng.heritagenexus.dto.CarouselDTO;
import com.sheng.heritagenexus.entity.Carousel;
import com.sheng.heritagenexus.vo.CarouselVO;
import com.sheng.heritagenexus.vo.PageVO;

import java.util.List;

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/21 11:51
 */
public interface CarouselService {
    
    void add (CarouselDTO carouselDTO);

    void updateById(CarouselDTO carouselDTO);

    void deleteById(Integer id);

    void deleteBatch(List<Integer> ids);

    List<CarouselVO> selectAll(Carousel carousel);

    CarouselVO selectById(Integer id);

    PageVO<CarouselVO> selectPage(Carousel carousel, Integer pageNum, Integer pageSize);
}
