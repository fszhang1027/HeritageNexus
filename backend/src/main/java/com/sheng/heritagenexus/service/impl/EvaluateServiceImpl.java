package com.sheng.heritagenexus.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.sheng.heritagenexus.dto.EvaluateDTO;
import com.sheng.heritagenexus.entity.Evaluate;
import com.sheng.heritagenexus.mapper.EvaluateMapper;
import com.sheng.heritagenexus.service.EvaluateService;
import com.sheng.heritagenexus.vo.EvaluateVO;
import com.sheng.heritagenexus.vo.PageVO;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/28 16:21
 */
@Service
public class EvaluateServiceImpl implements EvaluateService {
    
    @Resource
    private EvaluateMapper evaluateMapper;

    @Override
    public void add(EvaluateDTO dto){
        Evaluate evaluate = new Evaluate();
        BeanUtil.copyProperties(dto, evaluate);
        evaluate.setTime(DateUtil.now());
        evaluateMapper.insert(evaluate);
    }

    @Override
    public void updateById(EvaluateDTO dto){
        Evaluate evaluate = new Evaluate();
        BeanUtil.copyProperties(dto, evaluate);
        evaluateMapper.updateById(evaluate);
    }

    @Override
    public void deleteById(Integer id){
        evaluateMapper.deleteById(id);
    }

    @Override
    public void deleteBatch(List<Integer> ids){
        evaluateMapper.deleteBatchByIds(ids);
    }

    @Override
    public List<EvaluateVO> selectAll(Evaluate evaluate){
        List<Evaluate> evaluateList = evaluateMapper.selectAll(evaluate);
        return evaluateList.stream().map(e -> {
            EvaluateVO vo = new EvaluateVO();
            BeanUtil.copyProperties(e, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public EvaluateVO selectById(Integer id){
        Evaluate evaluate = evaluateMapper.selectById(id);
        if (evaluate == null) {
            return null;
        }
        EvaluateVO vo = new EvaluateVO();
        BeanUtil.copyProperties(evaluate, vo);
        return vo;
    }

    @Override
    public PageVO<EvaluateVO> selectPage(Evaluate evaluate, Integer pageNum, Integer pageSize){
        PageHelper.startPage(pageNum, pageSize);
        List<Evaluate> evaluateList = evaluateMapper.selectAll(evaluate);
        PageInfo<Evaluate> pageInfo = PageInfo.of(evaluateList);
        List<EvaluateVO> voList = evaluateList.stream().map(e -> {
            EvaluateVO vo = new EvaluateVO();
            BeanUtil.copyProperties(e, vo);
            return vo;
        }).collect(Collectors.toList());
        PageInfo<EvaluateVO> voPageInfo = PageInfo.of(voList);
        BeanUtil.copyProperties(pageInfo, voPageInfo, "list");
        return PageVO.from(voPageInfo);
    }

}
