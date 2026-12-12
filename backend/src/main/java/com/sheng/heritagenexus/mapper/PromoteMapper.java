package com.sheng.heritagenexus.mapper;

import com.sheng.heritagenexus.vo.PopularVideoVO;

import com.sheng.heritagenexus.entity.Promote;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/20 18:40
 */
@Mapper
public interface PromoteMapper {
    int insert(Promote promote);

    void updateById(Promote promote);

    void deleteById(Integer id);

    Promote selectById(Integer id);

    List<Promote> selectAll(Promote promote);

    void updateViews(Integer id);

    void deleteBatchByIds(List<Integer> ids);

    List<PopularVideoVO> selectPopular();
}
