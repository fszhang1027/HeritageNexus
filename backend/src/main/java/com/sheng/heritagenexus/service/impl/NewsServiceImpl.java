package com.sheng.heritagenexus.service.impl;

import com.sheng.heritagenexus.service.knowledge.KnowledgeService;

import com.sheng.heritagenexus.converter.ContentConverter;
import java.time.LocalDateTime;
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

@Service
public class NewsServiceImpl implements NewsService {

    @Resource
    private KnowledgeService knowledge;

    @Resource
    private ContentConverter converter;

    @Resource
    private NewsMapper newsMapper;

    @Override
    public void add(NewsDTO newsDTO) {
        News news = converter.toEntity(newsDTO);
        news.setTime(LocalDateTime.now());
        news.setViews(0);
        newsMapper.insert(news);
        knowledge.invalidate();
    }

    @Override
    public void updateById(NewsDTO newsDTO) {
        News news = converter.toEntity(newsDTO);
        newsMapper.updateById(news);
        knowledge.invalidate();
    }

    @Override
    public void deleteById(Integer id) {
        newsMapper.deleteById(id);
        knowledge.invalidate();
    }

    @Override
    public void deleteBatch(List<Integer> ids) {
        newsMapper.deleteBatchByIds(ids);
        knowledge.invalidate();
    }

    @Override
    public List<NewsVO> selectAll(News news) {
        List<News> newsList = newsMapper.selectAll(news);
        return newsList.stream().map(converter::toView).toList();
    }

    @Override
    public NewsVO selectById(Integer id) {
        newsMapper.updateViews(id);
        News news = newsMapper.selectById(id);
        if (news == null) {
            return null;
        }
        return converter.toView(news);
    }

    @Override
    public PageVO<NewsVO> selectPage(News news, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<News> newsList = newsMapper.selectAll(news);
        PageInfo<News> pageInfo = PageInfo.of(newsList);
        return PageVO.convert(pageInfo, converter::toView);
    }

}
