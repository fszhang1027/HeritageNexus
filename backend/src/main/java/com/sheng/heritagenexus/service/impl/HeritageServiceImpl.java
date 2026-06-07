package com.sheng.heritagenexus.service.impl;

import cn.hutool.core.bean.BeanUtil;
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
import java.util.List;
import java.util.stream.Collectors;

@Service
public class HeritageServiceImpl implements HeritageService {

    @Resource
    private HeritageMapper heritageMapper;

    @Override
    public void add(HeritageDTO heritageDTO) {
        Heritage heritage = new Heritage();
        BeanUtil.copyProperties(heritageDTO, heritage);
        heritage.setViews(0);
        heritageMapper.insert(heritage);
    }

    @Override
    public void updateById(HeritageDTO heritageDTO) {
        Heritage heritage = new Heritage();
        BeanUtil.copyProperties(heritageDTO, heritage);
        heritageMapper.updateById(heritage);
    }

    @Override
    public void deleteById(Integer id) {
        heritageMapper.deleteById(id);
    }

    @Override
    public void deleteBatch(List<Integer> ids) {
        heritageMapper.deleteBatchByIds(ids);
    }

    @Override
    public List<HeritageVO> selectAll(Heritage heritage) {
        List<Heritage> heritageList = heritageMapper.selectAll(heritage);
        return heritageList.stream()
                .map(entity -> {
                    HeritageVO vo = new HeritageVO();
                    BeanUtil.copyProperties(entity, vo);
                    return vo;
                })
                .collect(Collectors.toList());
    }

    @Override
    public HeritageVO selectById(Integer id) {
        heritageMapper.updateViews(id);
        Heritage heritage = heritageMapper.selectById(id);
        if (heritage == null) {
            return null;
        }
        HeritageVO vo = new HeritageVO();
        BeanUtil.copyProperties(heritage, vo);
        return vo;
    }

    @Override
    public PageVO<HeritageVO> selectPage(Heritage heritage, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Heritage> heritageList = heritageMapper.selectAll(heritage);
        PageInfo<Heritage> pageInfo = PageInfo.of(heritageList);
        List<HeritageVO> voList = heritageList.stream()
                .map(entity -> {
                    HeritageVO vo = new HeritageVO();
                    BeanUtil.copyProperties(entity, vo);
                    return vo;
                })
                .collect(Collectors.toList());
        PageInfo<HeritageVO> voPageInfo = PageInfo.of(voList);
        BeanUtil.copyProperties(pageInfo, voPageInfo, "list");
        return PageVO.from(voPageInfo);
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
