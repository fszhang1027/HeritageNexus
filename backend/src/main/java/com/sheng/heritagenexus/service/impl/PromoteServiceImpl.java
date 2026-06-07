package com.sheng.heritagenexus.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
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
import java.util.stream.Collectors;

@Service
public class PromoteServiceImpl implements PromoteService {
    @Resource
    private PromoteMapper promoteMapper;

    @Override
    public void add(PromoteDTO promoteDTO) {
        Promote promote = new Promote();
        BeanUtil.copyProperties(promoteDTO, promote);
        promote.setViews(0);
        promote.setTime(DateUtil.today());
        promoteMapper.insert(promote);
    }

    @Override
    public void updateById(PromoteDTO promoteDTO) {
        Promote promote = new Promote();
        BeanUtil.copyProperties(promoteDTO, promote);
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
        return promoteList.stream()
                .map(entity -> {
                    PromoteVO vo = new PromoteVO();
                    BeanUtil.copyProperties(entity, vo);
                    return vo;
                })
                .collect(Collectors.toList());
    }

    @Override
    public PromoteVO selectById(Integer id) {
        promoteMapper.updateViews(id);
        Promote promote = promoteMapper.selectById(id);
        if (promote == null) {
            return null;
        }
        PromoteVO vo = new PromoteVO();
        BeanUtil.copyProperties(promote, vo);
        return vo;
    }

    @Override
    public PageVO<PromoteVO> selectPage(Promote promote, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Promote> promoteList = promoteMapper.selectAll(promote);
        PageInfo<Promote> pageInfo = PageInfo.of(promoteList);
        List<PromoteVO> voList = promoteList.stream()
                .map(entity -> {
                    PromoteVO vo = new PromoteVO();
                    BeanUtil.copyProperties(entity, vo);
                    return vo;
                })
                .collect(Collectors.toList());
        PageInfo<PromoteVO> voPageInfo = PageInfo.of(voList);
        BeanUtil.copyProperties(pageInfo, voPageInfo, "list");
        return PageVO.from(voPageInfo);
    }
}
