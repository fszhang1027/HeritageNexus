package com.sheng.heritagenexus.service;

import com.sheng.heritagenexus.dto.EnrollDTO;
import com.sheng.heritagenexus.entity.Enroll;
import com.sheng.heritagenexus.vo.EnrollVO;
import com.sheng.heritagenexus.vo.PageVO;

import java.util.List;

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/17 21:48
 */
public interface EnrollService {
    
    void add (EnrollDTO enrollDTO);

    void updateById(EnrollDTO enrollDTO);

    void deleteById(Integer id);

    void deleteBatch(List<Integer> ids);

    List<EnrollVO> selectAll(Enroll enroll);

    EnrollVO selectById(Integer id);

    PageVO<EnrollVO> selectPage(Enroll enroll, Integer pageNum, Integer pageSize);

    long selectCountByStatus(String status);

    long selectCountByDayAndStatus(String day);
}
