package com.sheng.heritagenexus.service;

import com.sheng.heritagenexus.dto.EvaluateDTO;
import com.sheng.heritagenexus.entity.Evaluate;
import com.sheng.heritagenexus.vo.EvaluateVO;
import com.sheng.heritagenexus.vo.PageVO;

import java.util.List;

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/28 16:20
 */
public interface EvaluateService {
    
    void add (EvaluateDTO evaluateDTO);

    void updateById(EvaluateDTO evaluateDTO);

    void deleteById(Integer id);

    void deleteBatch(List<Integer> ids);

    List<EvaluateVO> selectAll(Evaluate evaluate);

    EvaluateVO selectById(Integer id);

    PageVO<EvaluateVO> selectPage(Evaluate evaluate, Integer pageNum, Integer pageSize);
    
}
