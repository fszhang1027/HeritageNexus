package com.sheng.heritagenexus.service;

import com.sheng.heritagenexus.dto.ClassifyDTO;
import com.sheng.heritagenexus.entity.Classify;
import com.sheng.heritagenexus.vo.ClassifyVO;
import com.sheng.heritagenexus.vo.PageVO;

import java.util.List;

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/17 21:48
 */
public interface ClassifyService {
    
    void add (ClassifyDTO classifyDTO);

    void updateById(ClassifyDTO classifyDTO);

    void deleteById(Integer id);

    void deleteBatch(List<Integer> ids);

    List<ClassifyVO> selectAll(Classify classify);

    ClassifyVO selectById(Integer id);

    PageVO<ClassifyVO> selectPage(Classify classify, Integer pageNum, Integer pageSize);
    
}
