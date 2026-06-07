package com.sheng.heritagenexus.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.sheng.heritagenexus.dto.ClassifyDTO;
import com.sheng.heritagenexus.entity.Classify;
import com.sheng.heritagenexus.mapper.ClassifyMapper;
import com.sheng.heritagenexus.service.ClassifyService;
import com.sheng.heritagenexus.vo.ClassifyVO;
import com.sheng.heritagenexus.vo.PageVO;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/17 21:49
 */
@Service
public class ClassifyServiceImpl implements ClassifyService {

    @Resource
    private ClassifyMapper classifyMapper;

    @Override
    public void add(ClassifyDTO dto){
        Classify classify = new Classify();
        BeanUtil.copyProperties(dto, classify);
        classifyMapper.insert(classify);
    }

    @Override
    public void updateById(ClassifyDTO dto){
        Classify classify = new Classify();
        BeanUtil.copyProperties(dto, classify);
        classifyMapper.updateById(classify);
    }

    @Override
    public void deleteById(Integer id){
        classifyMapper.deleteById(id);
    }

    @Override
    public void deleteBatch(List<Integer> ids){
        classifyMapper.deleteBatchByIds(ids);
    }

    @Override
    public List<ClassifyVO> selectAll(Classify classify){
        List<Classify> classifyList = classifyMapper.selectAll(classify);
        return classifyList.stream().map(e -> {
            ClassifyVO vo = new ClassifyVO();
            BeanUtil.copyProperties(e, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public ClassifyVO selectById(Integer id){
        Classify classify = classifyMapper.selectById(id);
        if (classify == null) {
            return null;
        }
        ClassifyVO vo = new ClassifyVO();
        BeanUtil.copyProperties(classify, vo);
        return vo;
    }

    @Override
    public PageVO<ClassifyVO> selectPage(Classify classify, Integer pageNum, Integer pageSize){
        PageHelper.startPage(pageNum, pageSize);
        List<Classify> classifyList = classifyMapper.selectAll(classify);
        PageInfo<Classify> pageInfo = PageInfo.of(classifyList);
        List<ClassifyVO> voList = classifyList.stream().map(e -> {
            ClassifyVO vo = new ClassifyVO();
            BeanUtil.copyProperties(e, vo);
            return vo;
        }).collect(Collectors.toList());
        PageInfo<ClassifyVO> voPageInfo = PageInfo.of(voList);
        BeanUtil.copyProperties(pageInfo, voPageInfo, "list");
        return PageVO.from(voPageInfo);
    }

}
