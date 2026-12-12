package com.sheng.heritagenexus.service;

import com.sheng.heritagenexus.vo.PopularVideoVO;

import com.sheng.heritagenexus.dto.PromoteDTO;
import com.sheng.heritagenexus.entity.Promote;
import com.sheng.heritagenexus.vo.PageVO;
import com.sheng.heritagenexus.vo.PromoteVO;

import java.util.List;

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/20 18:45
 */
public interface PromoteService {
    void add (PromoteDTO promoteDTO);

    void updateById(PromoteDTO promoteDTO);

    void deleteById(Integer id);

    void deleteBatch(List<Integer> ids);

    List<PromoteVO> selectAll(Promote promote);

    PromoteVO selectById(Integer id);

    PageVO<PromoteVO> selectPage(Promote promote, Integer pageNum, Integer pageSize);

    List<PopularVideoVO> selectPopular();
}
