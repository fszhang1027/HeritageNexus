package com.sheng.heritagenexus.service;

import com.sheng.heritagenexus.dto.NewsDTO;
import com.sheng.heritagenexus.entity.News;
import com.sheng.heritagenexus.vo.NewsVO;
import com.sheng.heritagenexus.vo.PageVO;

import java.util.List;

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/21 13:15
 */
public interface NewsService {
    void add (NewsDTO newsDTO);

    void updateById(NewsDTO newsDTO);

    void deleteById(Integer id);

    void deleteBatch(List<Integer> ids);

    List<NewsVO> selectAll(News news);

    NewsVO selectById(Integer id);

    PageVO<NewsVO> selectPage(News news, Integer pageNum, Integer pageSize);
}
