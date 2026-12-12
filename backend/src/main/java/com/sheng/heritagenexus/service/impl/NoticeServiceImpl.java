package com.sheng.heritagenexus.service.impl;

import com.sheng.heritagenexus.common.cache.SharedCache;

import com.sheng.heritagenexus.converter.ContentConverter;
import java.time.LocalDateTime;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.sheng.heritagenexus.dto.NoticeDTO;
import com.sheng.heritagenexus.entity.Notice;
import com.sheng.heritagenexus.mapper.NoticeMapper;
import com.sheng.heritagenexus.service.NoticeService;
import com.sheng.heritagenexus.vo.NoticeVO;
import com.sheng.heritagenexus.vo.PageVO;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class NoticeServiceImpl implements NoticeService {

    @Resource
    private ContentConverter converter;

    @Resource
    private SharedCache cache;

    @Resource
    private NoticeMapper noticeMapper;

    @Override
    public void add(NoticeDTO noticeDTO) {
        Notice notice = converter.toEntity(noticeDTO);
        notice.setTime(LocalDateTime.now());
        noticeMapper.insert(notice);
        cache.evict(SharedCache.NOTICES);
    }

    @Override
    public void updateById(NoticeDTO noticeDTO) {
        Notice notice = converter.toEntity(noticeDTO);
        noticeMapper.updateById(notice);
        cache.evict(SharedCache.NOTICES);
    }

    @Override
    public void deleteById(Integer id) {
        noticeMapper.deleteById(id);
        cache.evict(SharedCache.NOTICES);
    }

    @Override
    public void deleteBatch(List<Integer> ids) {
        noticeMapper.deleteBatchByIds(ids);
        cache.evict(SharedCache.NOTICES);
    }

    @Override
    public List<NoticeVO> selectAll(Notice notice) {
        if (notice == null || notice.getTitle() == null) {
            return cache.get(SharedCache.NOTICES, () -> queryAll(null));
        }
        return queryAll(notice);
    }

    private List<NoticeVO> queryAll(Notice notice) {
        List<Notice> noticeList = noticeMapper.selectAll(notice);
        return noticeList.stream().map(converter::toView).toList();
    }

    @Override
    public NoticeVO selectById(Integer id) {
        Notice notice = noticeMapper.selectById(id);
        if (notice == null) {
            return null;
        }
        return converter.toView(notice);
    }

    @Override
    public PageVO<NoticeVO> selectPage(Notice notice, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Notice> noticeList = noticeMapper.selectAll(notice);
        PageInfo<Notice> pageInfo = PageInfo.of(noticeList);
        return PageVO.convert(pageInfo, converter::toView);
    }
}
