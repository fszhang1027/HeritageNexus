package com.sheng.heritagenexus.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.sheng.heritagenexus.dto.CollectDTO;
import com.sheng.heritagenexus.entity.Collect;
import com.sheng.heritagenexus.mapper.CollectMapper;
import com.sheng.heritagenexus.service.CollectService;
import com.sheng.heritagenexus.vo.CollectVO;
import com.sheng.heritagenexus.vo.PageVO;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/29 22:14
 */
@Service
public class CollectServiceImpl implements CollectService {

    @Resource
    private CollectMapper collectMapper;

    @Override
    public void add(CollectDTO dto) {
        Collect collect = new Collect();
        BeanUtil.copyProperties(dto, collect);
        Collect dbCollect = collectMapper.selectByActivityIdAndUserId(collect.getActivityId(), collect.getUserId());
        if (dbCollect != null) {
            collectMapper.deleteById(dbCollect.getId());
        } else {
            collect.setTime(DateUtil.now());
            collectMapper.insert(collect);
        }
    }

    @Override
    public void updateById(CollectDTO dto){
        Collect collect = new Collect();
        BeanUtil.copyProperties(dto, collect);
        collectMapper.updateById(collect);
    }

    @Override
    public void deleteById(Integer id){
        collectMapper.deleteById(id);
    }

    @Override
    public void deleteBatch(List<Integer> ids){
        collectMapper.deleteBatchByIds(ids);
    }

    @Override
    public List<CollectVO> selectAll(Collect collect){
        List<Collect> collectList = collectMapper.selectAll(collect);
        return collectList.stream().map(e -> {
            CollectVO vo = new CollectVO();
            BeanUtil.copyProperties(e, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public CollectVO selectById(Integer id){
        Collect collect = collectMapper.selectById(id);
        if (collect == null) {
            return null;
        }
        CollectVO vo = new CollectVO();
        BeanUtil.copyProperties(collect, vo);
        return vo;
    }

    @Override
    public PageVO<CollectVO> selectPage(Collect collect, Integer pageNum, Integer pageSize){
        PageHelper.startPage(pageNum, pageSize);
        List<Collect> collectList = collectMapper.selectAll(collect);
        PageInfo<Collect> pageInfo = PageInfo.of(collectList);
        List<CollectVO> voList = collectList.stream().map(e -> {
            CollectVO vo = new CollectVO();
            BeanUtil.copyProperties(e, vo);
            return vo;
        }).collect(Collectors.toList());
        PageInfo<CollectVO> voPageInfo = PageInfo.of(voList);
        BeanUtil.copyProperties(pageInfo, voPageInfo, "list");
        return PageVO.from(voPageInfo);
    }
}
