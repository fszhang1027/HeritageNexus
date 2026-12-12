package com.sheng.heritagenexus.service;

import com.sheng.heritagenexus.dto.HeritageDTO;
import com.sheng.heritagenexus.entity.Heritage;
import com.sheng.heritagenexus.vo.HeritageVO;
import com.sheng.heritagenexus.vo.PageVO;

import com.sheng.heritagenexus.vo.HomeCardVO;
import java.util.List;

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/18 13:16
 */
public interface HeritageService {
    void add (HeritageDTO heritageDTO);

    void updateById(HeritageDTO heritageDTO);

    void deleteById(Integer id);

    void deleteBatch(List<Integer> ids);

    List<HomeCardVO> selectPopular();

    List<HeritageVO> selectAll(Heritage heritage);

    HeritageVO selectById(Integer id);

    PageVO<HeritageVO> selectPage(Heritage heritage, Integer pageNum, Integer pageSize);

    long selectCount();

    long selectCountByClassifyId(Integer classifyId);
}
