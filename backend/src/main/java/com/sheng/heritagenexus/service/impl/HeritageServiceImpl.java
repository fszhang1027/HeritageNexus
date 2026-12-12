package com.sheng.heritagenexus.service.impl;

import com.sheng.heritagenexus.service.knowledge.KnowledgeService;

import com.sheng.heritagenexus.common.cache.SharedCache;

import com.sheng.heritagenexus.converter.ContentConverter;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.sheng.heritagenexus.dto.HeritageDTO;
import com.sheng.heritagenexus.entity.Heritage;
import com.sheng.heritagenexus.mapper.HeritageMapper;
import com.sheng.heritagenexus.service.HeritageService;
import com.sheng.heritagenexus.vo.HeritageVO;
import com.sheng.heritagenexus.vo.PageVO;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import com.sheng.heritagenexus.vo.HomeCardVO;
import java.util.List;

@Service
public class HeritageServiceImpl implements HeritageService {

    @Resource
    private KnowledgeService knowledge;

    @Resource
    private ContentConverter converter;

    @Resource
    private SharedCache cache;

    @Resource
    private HeritageMapper heritageMapper;

    @Override
    public void add(HeritageDTO heritageDTO) {
        Heritage heritage = converter.toEntity(heritageDTO);
        heritage.setViews(0);
        heritageMapper.insert(heritage);
        knowledge.invalidate();
        cache.evict(SharedCache.HERITAGE, SharedCache.CAROUSEL, SharedCache.COUNTS, SharedCache.PIE);
    }

    @Override
    public void updateById(HeritageDTO heritageDTO) {
        Heritage heritage = converter.toEntity(heritageDTO);
        heritageMapper.updateById(heritage);
        knowledge.invalidate();
        cache.evict(SharedCache.HERITAGE, SharedCache.CAROUSEL, SharedCache.COUNTS, SharedCache.PIE);
    }

    @Override
    public void deleteById(Integer id) {
        heritageMapper.deleteById(id);
        knowledge.invalidate();
        cache.evict(SharedCache.HERITAGE, SharedCache.CAROUSEL, SharedCache.COUNTS, SharedCache.PIE);
    }

    @Override
    public void deleteBatch(List<Integer> ids) {
        heritageMapper.deleteBatchByIds(ids);
        knowledge.invalidate();
        cache.evict(SharedCache.HERITAGE, SharedCache.CAROUSEL, SharedCache.COUNTS, SharedCache.PIE);
    }

    @Override
    public List<HomeCardVO> selectPopular() {
        return cache.get(SharedCache.HERITAGE, heritageMapper::selectPopular);
    }

    @Override
    public List<HeritageVO> selectAll(Heritage heritage) {
        List<Heritage> heritageList = heritageMapper.selectAll(heritage);
        return heritageList.stream().map(converter::toView).toList();
    }

    @Override
    public HeritageVO selectById(Integer id) {
        heritageMapper.updateViews(id);
        Heritage heritage = heritageMapper.selectById(id);
        if (heritage == null) {
            return null;
        }
        return converter.toView(heritage);
    }

    @Override
    public PageVO<HeritageVO> selectPage(Heritage heritage, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Heritage> heritageList = heritageMapper.selectAll(heritage);
        PageInfo<Heritage> pageInfo = PageInfo.of(heritageList);
        return PageVO.convert(pageInfo, converter::toView);
    }

    @Override
    public long selectCount() {
        return heritageMapper.selectCount();
    }

    @Override
    public long selectCountByClassifyId(Integer classifyId) {
        return heritageMapper.selectCountByClassifyId(classifyId);
    }

}
