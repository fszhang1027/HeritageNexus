package com.sheng.heritagenexus.service.impl;

import com.sheng.heritagenexus.common.auth.SecurityContext;

import com.sheng.heritagenexus.converter.AccountConverter;
import java.time.LocalDateTime;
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

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/23 16:30
 */
@Service
public class FeedbackServiceImpl implements FeedbackService {
    @Resource
    private AccountConverter converter;

    @Resource
    private FeedbackMapper feedbackMapper;

    @Override
    public void add(FeedbackDTO dto){
        Feedback feedback = converter.toEntity(dto);
        feedback.setId(null);
        feedback.setUserId(SecurityContext.userId());
        feedback.setAnswer(null);
        feedback.setTime(LocalDateTime.now());
        feedbackMapper.insert(feedback);
    }

    @Override
    public void updateById(FeedbackDTO dto){
        Feedback feedback = converter.toEntity(dto);
        feedbackMapper.updateById(feedback);
    }

    @Override
    public void deleteById(Integer id){
        if (!SecurityContext.isAdmin()) {
            Feedback stored = feedbackMapper.selectById(id);
            SecurityContext.checkOwner(stored == null ? null : stored.getUserId());
        }
        feedbackMapper.deleteById(id);
    }

    @Override
    public void deleteBatch(List<Integer> ids){
        feedbackMapper.deleteBatchByIds(ids);
    }

    @Override
    public List<FeedbackVO> selectAll(Feedback feedback){
        List<Feedback> feedbackList = feedbackMapper.selectAll(feedback);
        return feedbackList.stream().map(converter::toView).toList();
    }

    @Override
    public FeedbackVO selectById(Integer id){
        Feedback feedback = feedbackMapper.selectById(id);
        if (feedback == null) {
            return null;
        }
        return converter.toView(feedback);
    }

    @Override
    public PageVO<FeedbackVO> selectPage(Feedback feedback, Integer pageNum, Integer pageSize){
        if (!SecurityContext.isAdmin()) {
            feedback.setUserId(SecurityContext.userId());
        }
        PageHelper.startPage(pageNum, pageSize);
        List<Feedback> feedbackList = feedbackMapper.selectAll(feedback);
        PageInfo<Feedback> pageInfo = PageInfo.of(feedbackList);
        return PageVO.convert(pageInfo, converter::toView);
    }
}
