package com.sheng.heritagenexus.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.sheng.heritagenexus.common.Constants;
import com.sheng.heritagenexus.dto.EnrollDTO;
import com.sheng.heritagenexus.entity.Activity;
import com.sheng.heritagenexus.entity.Enroll;
import com.sheng.heritagenexus.common.exception.CustomException;
import com.sheng.heritagenexus.mapper.ActivityMapper;
import com.sheng.heritagenexus.mapper.EnrollMapper;
import com.sheng.heritagenexus.service.EnrollService;
import com.sheng.heritagenexus.vo.EnrollVO;
import com.sheng.heritagenexus.vo.PageVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/17 21:49
 */
@Service
public class EnrollServiceImpl implements EnrollService {
    @Resource
    private EnrollMapper enrollMapper;
    @Resource
    private ActivityMapper activityMapper;

    @Override
    public void add(EnrollDTO dto) {
        Enroll enroll = new Enroll();
        BeanUtil.copyProperties(dto, enroll);
        Enroll dbEnroll = enrollMapper.selectByUserIdAndActivityId(enroll.getUserId(), enroll.getActivityId());
        if (dbEnroll != null) {
            throw new CustomException(500, "报名失败！您已经报名过该活动");
        }
        enroll.setTime(DateUtil.now());
        enroll.setStatus(Constants.ENROLL_STATUS_WAIT);
        enrollMapper.insert(enroll);
    }

    @Override
    @Transactional
    public void updateById(EnrollDTO dto) {
        Enroll enroll = new Enroll();
        BeanUtil.copyProperties(dto, enroll);
        if (Constants.ENROLL_STATUS_PASSED.equals(enroll.getStatus())) {
            Integer activityId = enroll.getActivityId();
            Activity activity = activityMapper.selectById(activityId);
            activity.setNum(activity.getNum() + 1);
            activityMapper.updateById(activity);
        }
        enrollMapper.updateById(enroll);
    }

    @Override
    public void deleteById(Integer id){
        enrollMapper.deleteById(id);
    }

    @Override
    public void deleteBatch(List<Integer> ids){
        enrollMapper.deleteBatchByIds(ids);
    }

    @Override
    public List<EnrollVO> selectAll(Enroll enroll){
        List<Enroll> enrollList = enrollMapper.selectAll(enroll);
        return enrollList.stream().map(e -> {
            EnrollVO vo = new EnrollVO();
            BeanUtil.copyProperties(e, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public EnrollVO selectById(Integer id){
        Enroll enroll = enrollMapper.selectById(id);
        if (enroll == null) {
            return null;
        }
        EnrollVO vo = new EnrollVO();
        BeanUtil.copyProperties(enroll, vo);
        return vo;
    }

    @Override
    public PageVO<EnrollVO> selectPage(Enroll enroll, Integer pageNum, Integer pageSize){
        PageHelper.startPage(pageNum, pageSize);
        List<Enroll> enrollList = enrollMapper.selectAll(enroll);
        PageInfo<Enroll> pageInfo = PageInfo.of(enrollList);
        List<EnrollVO> voList = enrollList.stream().map(e -> {
            EnrollVO vo = new EnrollVO();
            BeanUtil.copyProperties(e, vo);
            return vo;
        }).collect(Collectors.toList());
        PageInfo<EnrollVO> voPageInfo = PageInfo.of(voList);
        BeanUtil.copyProperties(pageInfo, voPageInfo, "list");
        return PageVO.from(voPageInfo);
    }

    @Override
    public long selectCountByStatus(String status){
        return enrollMapper.selectCountByStatus(status);
    }

    @Override
    public long selectCountByDayAndStatus(String day) {
        if (day == null || day.trim().isEmpty()) {
            return 0;
        }
        return enrollMapper.selectCountByDayAndStatus(day, Constants.ENROLL_STATUS_PASSED, Constants.ENROLL_STATUS_WAIT);
    }
}
