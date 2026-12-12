package com.sheng.heritagenexus.service.impl;

import com.sheng.heritagenexus.common.exception.CustomException;
import com.sheng.heritagenexus.mapper.ActivityMapper;
import org.springframework.transaction.annotation.Transactional;

import com.sheng.heritagenexus.common.auth.SecurityContext;

import com.sheng.heritagenexus.converter.ActivityConverter;
import java.time.LocalDateTime;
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

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/29 22:14
 */
@Service
public class CollectServiceImpl implements CollectService {

    @Resource
    private ActivityConverter converter;

    @Resource
    private CollectMapper collectMapper;
    @Resource
    private ActivityMapper activityMapper;

    @Override
    @Transactional
    public void add(CollectDTO dto) {
        if (activityMapper.lockById(dto.getActivityId()) == null) {
            throw new CustomException(404, "活动不存在");
        }
        Collect collect = converter.toEntity(dto);
        collect.setId(null);
        collect.setUserId(SecurityContext.userId());
        Collect dbCollect = collectMapper.selectByActivityIdAndUserId(collect.getActivityId(), collect.getUserId());
        if (dbCollect != null) {
            collectMapper.deleteById(dbCollect.getId());
        } else {
            collect.setTime(LocalDateTime.now());
            collectMapper.insert(collect);
        }
    }

    @Override
    public void updateById(CollectDTO dto){
        Collect collect = converter.toEntity(dto);
        collectMapper.updateById(collect);
    }

    @Override
    public void deleteById(Integer id){
        if (!SecurityContext.isAdmin()) {
            Collect stored = collectMapper.selectById(id);
            SecurityContext.checkOwner(stored == null ? null : stored.getUserId());
        }
        collectMapper.deleteById(id);
    }

    @Override
    public void deleteBatch(List<Integer> ids){
        collectMapper.deleteBatchByIds(ids);
    }

    @Override
    public List<CollectVO> selectAll(Collect collect){
        List<Collect> collectList = collectMapper.selectAll(collect);
        return collectList.stream().map(converter::toView).toList();
    }

    @Override
    public CollectVO selectById(Integer id){
        Collect collect = collectMapper.selectById(id);
        if (collect == null) {
            return null;
        }
        return converter.toView(collect);
    }

    @Override
    public PageVO<CollectVO> selectPage(Collect collect, Integer pageNum, Integer pageSize){
        if (!SecurityContext.isAdmin()) {
            collect.setUserId(SecurityContext.userId());
        }
        PageHelper.startPage(pageNum, pageSize);
        List<Collect> collectList = collectMapper.selectAll(collect);
        PageInfo<Collect> pageInfo = PageInfo.of(collectList);
        return PageVO.convert(pageInfo, converter::toView);
    }
}
