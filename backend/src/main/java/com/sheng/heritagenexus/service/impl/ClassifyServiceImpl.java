package com.sheng.heritagenexus.service.impl;

import com.sheng.heritagenexus.common.cache.SharedCache;

import com.sheng.heritagenexus.converter.ContentConverter;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.sheng.heritagenexus.dto.ClassifyDTO;
import com.sheng.heritagenexus.entity.Classify;
import com.sheng.heritagenexus.mapper.ClassifyMapper;
import com.sheng.heritagenexus.service.ClassifyService;
import com.sheng.heritagenexus.vo.ClassifyVO;
import com.sheng.heritagenexus.vo.PageVO;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/17 21:49
 */
@Service
public class ClassifyServiceImpl implements ClassifyService {

    @Resource
    private ContentConverter converter;

    @Resource
    private SharedCache cache;

    @Resource
    private ClassifyMapper classifyMapper;

    @Override
    public void add(ClassifyDTO dto){
        Classify classify = converter.toEntity(dto);
        classifyMapper.insert(classify);
        cache.evict(SharedCache.CATEGORIES, SharedCache.PIE);
    }

    @Override
    public void updateById(ClassifyDTO dto){
        Classify classify = converter.toEntity(dto);
        classifyMapper.updateById(classify);
        cache.evict(SharedCache.CATEGORIES, SharedCache.PIE);
    }

    @Override
    public void deleteById(Integer id){
        classifyMapper.deleteById(id);
        cache.evict(SharedCache.CATEGORIES, SharedCache.PIE);
    }

    @Override
    public void deleteBatch(List<Integer> ids){
        classifyMapper.deleteBatchByIds(ids);
        cache.evict(SharedCache.CATEGORIES, SharedCache.PIE);
    }

    @Override
    public List<ClassifyVO> selectAll(Classify classify){
        if (classify == null || classify.getName() == null) {
            return cache.get(SharedCache.CATEGORIES, () -> queryAll(null));
        }
        return queryAll(classify);
    }

    private List<ClassifyVO> queryAll(Classify classify) {
        List<Classify> classifyList = classifyMapper.selectAll(classify);
        return classifyList.stream().map(converter::toView).toList();
    }

    @Override
    public ClassifyVO selectById(Integer id){
        Classify classify = classifyMapper.selectById(id);
        if (classify == null) {
            return null;
        }
        return converter.toView(classify);
    }

    @Override
    public PageVO<ClassifyVO> selectPage(Classify classify, Integer pageNum, Integer pageSize){
        PageHelper.startPage(pageNum, pageSize);
        List<Classify> classifyList = classifyMapper.selectAll(classify);
        PageInfo<Classify> pageInfo = PageInfo.of(classifyList);
        return PageVO.convert(pageInfo, converter::toView);
    }

}
