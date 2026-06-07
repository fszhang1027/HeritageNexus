package com.sheng.heritagenexus.service;

import com.sheng.heritagenexus.dto.CollectDTO;
import com.sheng.heritagenexus.entity.Collect;
import com.sheng.heritagenexus.vo.CollectVO;
import com.sheng.heritagenexus.vo.PageVO;

import java.util.List;

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/29 22:14
 */
public interface CollectService {
    void add (CollectDTO collectDTO);

    void updateById(CollectDTO collectDTO);

    void deleteById(Integer id);

    void deleteBatch(List<Integer> ids);

    List<CollectVO> selectAll(Collect collect);

    CollectVO selectById(Integer id);

    PageVO<CollectVO> selectPage(Collect collect, Integer pageNum, Integer pageSize);
}
