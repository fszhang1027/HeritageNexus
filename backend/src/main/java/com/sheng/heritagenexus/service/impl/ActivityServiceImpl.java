package com.sheng.heritagenexus.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.sheng.heritagenexus.common.auth.LoginUser;
import com.sheng.heritagenexus.common.auth.SecurityContext;
import com.sheng.heritagenexus.dto.ActivityDTO;
import com.sheng.heritagenexus.entity.Activity;
import com.sheng.heritagenexus.entity.Collect;
import com.sheng.heritagenexus.mapper.ActivityMapper;
import com.sheng.heritagenexus.mapper.CollectMapper;
import com.sheng.heritagenexus.service.ActivityService;
import com.sheng.heritagenexus.vo.ActivityVO;
import com.sheng.heritagenexus.vo.PageVO;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ActivityServiceImpl implements ActivityService {

    @Resource
    private ActivityMapper activityMapper;
    @Resource
    private CollectMapper collectMapper;

    @Override
    public void add(ActivityDTO activityDTO) {
        Activity activity = new Activity();
        BeanUtil.copyProperties(activityDTO, activity);
        activity.setNum(0);
        activity.setStatus("报名中");
        activityMapper.insert(activity);
    }

    @Override
    public void updateById(ActivityDTO activityDTO) {
        Activity activity = new Activity();
        BeanUtil.copyProperties(activityDTO, activity);
        activityMapper.updateById(activity);
    }

    @Override
    public void deleteById(Integer id) {
        activityMapper.deleteById(id);
    }

    @Override
    public void deleteBatch(List<Integer> ids) {
        activityMapper.deleteBatchByIds(ids);
    }

    @Override
    public List<ActivityVO> selectAll(Activity activity) {
        List<Activity> activityList = activityMapper.selectAll(activity);
        return activityList.stream()
                .map(entity -> {
                    ActivityVO vo = new ActivityVO();
                    BeanUtil.copyProperties(entity, vo);
                    return vo;
                })
                .collect(Collectors.toList());
    }

    @Override
    public ActivityVO selectById(Integer id) {
        Activity activity = activityMapper.selectById(id);
        if (activity == null) {
            return null;
        }
        LoginUser currentUser = SecurityContext.getCurrentUser();
        if (currentUser != null) {
            Collect collect = collectMapper.selectByActivityIdAndUserId(id, currentUser.getId().intValue());
            activity.setUserCollect(collect != null);
        }
        ActivityVO vo = new ActivityVO();
        BeanUtil.copyProperties(activity, vo);
        return vo;
    }

    @Override
    public PageVO<ActivityVO> selectPage(Activity activity, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Activity> activityList = activityMapper.selectAll(activity);
        PageInfo<Activity> pageInfo = PageInfo.of(activityList);
        List<ActivityVO> voList = activityList.stream()
                .map(entity -> {
                    ActivityVO vo = new ActivityVO();
                    BeanUtil.copyProperties(entity, vo);
                    return vo;
                })
                .collect(Collectors.toList());
        PageInfo<ActivityVO> voPageInfo = PageInfo.of(voList);
        BeanUtil.copyProperties(pageInfo, voPageInfo, "list");
        return PageVO.from(voPageInfo);
    }

    @Override
    public long selectCount() {
        return activityMapper.selectCount();
    }
}
