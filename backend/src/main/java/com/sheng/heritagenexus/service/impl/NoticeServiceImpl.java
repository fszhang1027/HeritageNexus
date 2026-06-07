package com.sheng.heritagenexus.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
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
import java.util.stream.Collectors;

@Service
public class NoticeServiceImpl implements NoticeService {

    @Resource
    private NoticeMapper noticeMapper;

    @Override
    public void add(NoticeDTO noticeDTO) {
        Notice notice = new Notice();
        BeanUtil.copyProperties(noticeDTO, notice);
        notice.setTime(DateUtil.now());
        noticeMapper.insert(notice);
    }

    @Override
    public void updateById(NoticeDTO noticeDTO) {
        Notice notice = new Notice();
        BeanUtil.copyProperties(noticeDTO, notice);
        noticeMapper.updateById(notice);
    }

    @Override
    public void deleteById(Integer id) {
        noticeMapper.deleteById(id);
    }

    @Override
    public void deleteBatch(List<Integer> ids) {
        noticeMapper.deleteBatchByIds(ids);
    }

    @Override
    public List<NoticeVO> selectAll(Notice notice) {
        List<Notice> noticeList = noticeMapper.selectAll(notice);
        return noticeList.stream()
                .map(entity -> {
                    NoticeVO vo = new NoticeVO();
                    BeanUtil.copyProperties(entity, vo);
                    return vo;
                })
                .collect(Collectors.toList());
    }

    @Override
    public NoticeVO selectById(Integer id) {
        Notice notice = noticeMapper.selectById(id);
        if (notice == null) {
            return null;
        }
        NoticeVO vo = new NoticeVO();
        BeanUtil.copyProperties(notice, vo);
        return vo;
    }

    @Override
    public PageVO<NoticeVO> selectPage(Notice notice, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Notice> noticeList = noticeMapper.selectAll(notice);
        PageInfo<Notice> pageInfo = PageInfo.of(noticeList);
        List<NoticeVO> voList = noticeList.stream()
                .map(entity -> {
                    NoticeVO vo = new NoticeVO();
                    BeanUtil.copyProperties(entity, vo);
                    return vo;
                })
                .collect(Collectors.toList());
        PageInfo<NoticeVO> voPageInfo = PageInfo.of(voList);
        BeanUtil.copyProperties(pageInfo, voPageInfo, "list");
        return PageVO.from(voPageInfo);
    }
}
