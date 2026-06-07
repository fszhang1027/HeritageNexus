package com.sheng.heritagenexus.service;

import com.sheng.heritagenexus.dto.NoticeDTO;
import com.sheng.heritagenexus.entity.Notice;
import com.sheng.heritagenexus.vo.NoticeVO;
import com.sheng.heritagenexus.vo.PageVO;

import java.util.List;

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/11 22:52
 */
public interface NoticeService {

    void add (NoticeDTO noticeDTO);

    void updateById(NoticeDTO noticeDTO);

    void deleteById(Integer id);

    void deleteBatch(List<Integer> ids);

    List<NoticeVO> selectAll(Notice notice);

    NoticeVO selectById(Integer id);

    PageVO<NoticeVO> selectPage(Notice notice, Integer pageNum, Integer pageSize);

}
