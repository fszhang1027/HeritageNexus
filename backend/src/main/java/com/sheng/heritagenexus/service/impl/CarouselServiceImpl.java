package com.sheng.heritagenexus.service.impl;

import com.sheng.heritagenexus.common.cache.SharedCache;

import com.sheng.heritagenexus.converter.ContentConverter;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.sheng.heritagenexus.dto.CarouselDTO;
import com.sheng.heritagenexus.entity.Carousel;
import com.sheng.heritagenexus.mapper.CarouselMapper;
import com.sheng.heritagenexus.service.CarouselService;
import com.sheng.heritagenexus.vo.CarouselVO;
import com.sheng.heritagenexus.vo.PageVO;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/21 11:51
 */
@Service
public class CarouselServiceImpl implements CarouselService {
    @Resource
    private ContentConverter converter;

    @Resource
    private SharedCache cache;

    @Resource
    private CarouselMapper carouselMapper;

    @Override
    public void add(CarouselDTO dto){
        Carousel carousel = converter.toEntity(dto);
        carouselMapper.insert(carousel);
        cache.evict(SharedCache.CAROUSEL);
    }

    @Override
    public void updateById(CarouselDTO dto){
        Carousel carousel = converter.toEntity(dto);
        carouselMapper.updateById(carousel);
        cache.evict(SharedCache.CAROUSEL);
    }

    @Override
    public void deleteById(Integer id){
        carouselMapper.deleteById(id);
        cache.evict(SharedCache.CAROUSEL);
    }

    @Override
    public void deleteBatch(List<Integer> ids){
        carouselMapper.deleteBatchByIds(ids);
        cache.evict(SharedCache.CAROUSEL);
    }

    @Override
    public List<CarouselVO> selectAll(Carousel carousel){
        if (carousel == null || carousel.getHeritageName() == null) {
            return cache.get(SharedCache.CAROUSEL, () -> queryAll(null));
        }
        return queryAll(carousel);
    }

    private List<CarouselVO> queryAll(Carousel carousel) {
        List<Carousel> carouselList = carouselMapper.selectAll(carousel);
        return carouselList.stream().map(converter::toView).toList();
    }

    @Override
    public CarouselVO selectById(Integer id){
        Carousel carousel = carouselMapper.selectById(id);
        if (carousel == null) {
            return null;
        }
        return converter.toView(carousel);
    }

    @Override
    public PageVO<CarouselVO> selectPage(Carousel carousel, Integer pageNum, Integer pageSize){
        PageHelper.startPage(pageNum, pageSize);
        List<Carousel> carouselList = carouselMapper.selectAll(carousel);
        PageInfo<Carousel> pageInfo = PageInfo.of(carouselList);
        return PageVO.convert(pageInfo, converter::toView);
    }
}
