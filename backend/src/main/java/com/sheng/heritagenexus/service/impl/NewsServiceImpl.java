package com.sheng.heritagenexus.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.sheng.heritagenexus.dto.NewsDTO;
import com.sheng.heritagenexus.entity.News;
import com.sheng.heritagenexus.mapper.NewsMapper;
import com.sheng.heritagenexus.service.NewsService;
import com.sheng.heritagenexus.vo.NewsVO;
import com.sheng.heritagenexus.vo.PageVO;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class NewsServiceImpl implements NewsService {

    @Resource
    private NewsMapper newsMapper;

    @Override
    public void add(NewsDTO newsDTO) {
        News news = new News();
        BeanUtil.copyProperties(newsDTO, news);
        news.setTime(DateUtil.now());
        news.setViews(0);
        newsMapper.insert(news);
    }

    @Override
    public void updateById(NewsDTO newsDTO) {
        News news = new News();
        BeanUtil.copyProperties(newsDTO, news);
        newsMapper.updateById(news);
    }

    @Override
    public void deleteById(Integer id) {
        newsMapper.deleteById(id);
    }

    @Override
    public void deleteBatch(List<Integer> ids) {
        newsMapper.deleteBatchByIds(ids);
    }

    @Override
    public List<NewsVO> selectAll(News news) {
        List<News> newsList = newsMapper.selectAll(news);
        return newsList.stream()
                .map(entity -> {
                    NewsVO vo = new NewsVO();
                    BeanUtil.copyProperties(entity, vo);
                    return vo;
                })
                .collect(Collectors.toList());
    }

    @Override
    public NewsVO selectById(Integer id) {
        newsMapper.updateViews(id);
        News news = newsMapper.selectById(id);
        if (news == null) {
            return null;
        }
        NewsVO vo = new NewsVO();
        BeanUtil.copyProperties(news, vo);
        return vo;
    }

    @Override
    public PageVO<NewsVO> selectPage(News news, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<News> newsList = newsMapper.selectAll(news);
        PageInfo<News> pageInfo = PageInfo.of(newsList);
        List<NewsVO> voList = newsList.stream()
                .map(entity -> {
                    NewsVO vo = new NewsVO();
                    BeanUtil.copyProperties(entity, vo);
                    return vo;
                })
                .collect(Collectors.toList());
        PageInfo<NewsVO> voPageInfo = PageInfo.of(voList);
        BeanUtil.copyProperties(pageInfo, voPageInfo, "list");
        return PageVO.from(voPageInfo);
    }

}
