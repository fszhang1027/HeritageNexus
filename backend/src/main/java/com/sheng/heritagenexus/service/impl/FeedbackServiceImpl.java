package com.sheng.heritagenexus.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.sheng.heritagenexus.dto.FeedbackDTO;
import com.sheng.heritagenexus.entity.Feedback;
import com.sheng.heritagenexus.mapper.FeedbackMapper;
import com.sheng.heritagenexus.service.FeedbackService;
import com.sheng.heritagenexus.vo.FeedbackVO;
import com.sheng.heritagenexus.vo.PageVO;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/23 16:30
 */
@Service
public class FeedbackServiceImpl implements FeedbackService {
    @Resource
    private FeedbackMapper feedbackMapper;

    @Override
    public void add(FeedbackDTO dto){
        Feedback feedback = new Feedback();
        BeanUtil.copyProperties(dto, feedback);
        feedback.setTime(DateUtil.now());
        feedbackMapper.insert(feedback);
    }

    @Override
    public void updateById(FeedbackDTO dto){
        Feedback feedback = new Feedback();
        BeanUtil.copyProperties(dto, feedback);
        feedbackMapper.updateById(feedback);
    }

    @Override
    public void deleteById(Integer id){
        feedbackMapper.deleteById(id);
    }

    @Override
    public void deleteBatch(List<Integer> ids){
        feedbackMapper.deleteBatchByIds(ids);
    }

    @Override
    public List<FeedbackVO> selectAll(Feedback feedback){
        List<Feedback> feedbackList = feedbackMapper.selectAll(feedback);
        return feedbackList.stream().map(e -> {
            FeedbackVO vo = new FeedbackVO();
            BeanUtil.copyProperties(e, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public FeedbackVO selectById(Integer id){
        Feedback feedback = feedbackMapper.selectById(id);
        if (feedback == null) {
            return null;
        }
        FeedbackVO vo = new FeedbackVO();
        BeanUtil.copyProperties(feedback, vo);
        return vo;
    }

    @Override
    public PageVO<FeedbackVO> selectPage(Feedback feedback, Integer pageNum, Integer pageSize){
        PageHelper.startPage(pageNum, pageSize);
        List<Feedback> feedbackList = feedbackMapper.selectAll(feedback);
        PageInfo<Feedback> pageInfo = PageInfo.of(feedbackList);
        List<FeedbackVO> voList = feedbackList.stream().map(e -> {
            FeedbackVO vo = new FeedbackVO();
            BeanUtil.copyProperties(e, vo);
            return vo;
        }).collect(Collectors.toList());
        PageInfo<FeedbackVO> voPageInfo = PageInfo.of(voList);
        BeanUtil.copyProperties(pageInfo, voPageInfo, "list");
        return PageVO.from(voPageInfo);
    }
}
