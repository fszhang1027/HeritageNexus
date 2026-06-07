package com.sheng.heritagenexus.service;

import com.sheng.heritagenexus.dto.FeedbackDTO;
import com.sheng.heritagenexus.entity.Feedback;
import com.sheng.heritagenexus.vo.FeedbackVO;
import com.sheng.heritagenexus.vo.PageVO;

import java.util.List;

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/23 16:29
 */
public interface FeedbackService {
    void add (FeedbackDTO feedbackDTO);

    void updateById(FeedbackDTO feedbackDTO);

    void deleteById(Integer id);

    void deleteBatch(List<Integer> ids);

    List<FeedbackVO> selectAll(Feedback feedback);

    FeedbackVO selectById(Integer id);

    PageVO<FeedbackVO> selectPage(Feedback feedback, Integer pageNum, Integer pageSize);
}
