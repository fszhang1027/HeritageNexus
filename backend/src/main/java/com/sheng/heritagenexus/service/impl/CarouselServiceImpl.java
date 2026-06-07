package com.sheng.heritagenexus.service.impl;

import cn.hutool.core.bean.BeanUtil;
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
import java.util.stream.Collectors;

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/21 11:51
 */
@Service
public class CarouselServiceImpl implements CarouselService {
    @Resource
    private CarouselMapper carouselMapper;

    @Override
    public void add(CarouselDTO dto){
        Carousel carousel = new Carousel();
        BeanUtil.copyProperties(dto, carousel);
        carouselMapper.insert(carousel);
    }

    @Override
    public void updateById(CarouselDTO dto){
        Carousel carousel = new Carousel();
        BeanUtil.copyProperties(dto, carousel);
        carouselMapper.updateById(carousel);
    }

    @Override
    public void deleteById(Integer id){
        carouselMapper.deleteById(id);
    }

    @Override
    public void deleteBatch(List<Integer> ids){
        carouselMapper.deleteBatchByIds(ids);
    }

    @Override
    public List<CarouselVO> selectAll(Carousel carousel){
        List<Carousel> carouselList = carouselMapper.selectAll(carousel);
        return carouselList.stream().map(e -> {
            CarouselVO vo = new CarouselVO();
            BeanUtil.copyProperties(e, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public CarouselVO selectById(Integer id){
        Carousel carousel = carouselMapper.selectById(id);
        if (carousel == null) {
            return null;
        }
        CarouselVO vo = new CarouselVO();
        BeanUtil.copyProperties(carousel, vo);
        return vo;
    }

    @Override
    public PageVO<CarouselVO> selectPage(Carousel carousel, Integer pageNum, Integer pageSize){
        PageHelper.startPage(pageNum, pageSize);
        List<Carousel> carouselList = carouselMapper.selectAll(carousel);
        PageInfo<Carousel> pageInfo = PageInfo.of(carouselList);
        List<CarouselVO> voList = carouselList.stream().map(e -> {
            CarouselVO vo = new CarouselVO();
            BeanUtil.copyProperties(e, vo);
            return vo;
        }).collect(Collectors.toList());
        PageInfo<CarouselVO> voPageInfo = PageInfo.of(voList);
        BeanUtil.copyProperties(pageInfo, voPageInfo, "list");
        return PageVO.from(voPageInfo);
    }
}
