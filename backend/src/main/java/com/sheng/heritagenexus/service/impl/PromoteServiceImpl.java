package com.sheng.heritagenexus.service.impl;

import com.sheng.heritagenexus.vo.PopularVideoVO;

import com.sheng.heritagenexus.converter.ContentConverter;
import java.time.LocalDateTime;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.sheng.heritagenexus.dto.PromoteDTO;
import com.sheng.heritagenexus.entity.Promote;
import com.sheng.heritagenexus.mapper.PromoteMapper;
import com.sheng.heritagenexus.service.PromoteService;
import com.sheng.heritagenexus.vo.PageVO;
import com.sheng.heritagenexus.vo.PromoteVO;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class PromoteServiceImpl implements PromoteService {
    @Resource
    private ContentConverter converter;

    @Resource
    private PromoteMapper promoteMapper;

    @Override
    public void add(PromoteDTO promoteDTO) {
        Promote promote = converter.toEntity(promoteDTO);
        promote.setViews(0);
        promote.setTime(LocalDateTime.now());
        promoteMapper.insert(promote);
    }

    @Override
    public void updateById(PromoteDTO promoteDTO) {
        Promote promote = converter.toEntity(promoteDTO);
        promoteMapper.updateById(promote);
    }

    @Override
    public void deleteById(Integer id) {
        promoteMapper.deleteById(id);
    }

    @Override
    public void deleteBatch(List<Integer> ids) {
        promoteMapper.deleteBatchByIds(ids);
    }

    @Override
    public List<PromoteVO> selectAll(Promote promote) {
        List<Promote> promoteList = promoteMapper.selectAll(promote);
        return promoteList.stream().map(converter::toView).toList();
    }

    @Override
    public PromoteVO selectById(Integer id) {
        promoteMapper.updateViews(id);
        Promote promote = promoteMapper.selectById(id);
        if (promote == null) {
            return null;
        }
        return converter.toView(promote);
    }

    @Override
    public PageVO<PromoteVO> selectPage(Promote promote, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Promote> promoteList = promoteMapper.selectAll(promote);
        PageInfo<Promote> pageInfo = PageInfo.of(promoteList);
        return PageVO.convert(pageInfo, converter::toView);
    }

    @Override
    public List<PopularVideoVO> selectPopular() {
        return promoteMapper.selectPopular();
    }
}
