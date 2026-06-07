package com.sheng.heritagenexus.mapper;

import com.sheng.heritagenexus.entity.Feedback;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/23 16:29
 */
@Mapper
public interface FeedbackMapper {
    int insert(Feedback feedback);

    void updateById(Feedback feedback);

    void deleteById(Integer id);

    Feedback selectById(Integer id);

    List<Feedback> selectAll(Feedback feedback);

    void deleteBatchByIds(List<Integer> ids);
}
