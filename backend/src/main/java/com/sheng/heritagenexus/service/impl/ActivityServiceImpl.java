package com.sheng.heritagenexus.service.impl;

import com.sheng.heritagenexus.common.cache.SharedCache;

import java.time.LocalDateTime;
import com.sheng.heritagenexus.common.exception.CustomException;

import com.sheng.heritagenexus.converter.ActivityConverter;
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
import com.sheng.heritagenexus.vo.HomeCardVO;
import java.util.List;

@Service
public class ActivityServiceImpl implements ActivityService {

    @Resource
    private ActivityConverter converter;

    @Resource
    private SharedCache cache;

    @Resource
    private ActivityMapper activityMapper;
    @Resource
    private CollectMapper collectMapper;

    @Override
    public void add(ActivityDTO activityDTO) {
        Activity activity = converter.toEntity(activityDTO);
        activity.setNum(0);
        resolveStatus(activity);
        activityMapper.insert(activity);
        cache.evict(SharedCache.ACTIVITY, SharedCache.COUNTS);
    }

    @Override
    public void updateById(ActivityDTO activityDTO) {
        Activity activity = converter.toEntity(activityDTO);
        resolveStatus(activity);
        activityMapper.updateById(activity);
        cache.evict(SharedCache.ACTIVITY, SharedCache.COUNTS);
    }

    private void resolveStatus(Activity activity) {
        LocalDateTime start = activity.getStartTime();
        LocalDateTime end = activity.getEndTime();
        if (start == null || end == null || !end.isAfter(start)) {
            throw new CustomException(400, "活动结束时间必须晚于开始时间");
        }
        LocalDateTime now = LocalDateTime.now();
        String status = activity.getStatus();
        if (!now.isBefore(end) || "已结束".equals(status)) {
            activity.setStatus("已结束");
        } else if (!now.isBefore(start) || "进行中".equals(status)) {
            activity.setStatus("进行中");
        } else {
            activity.setStatus("报名中");
        }
    }

    @Override
    public void deleteById(Integer id) {
        activityMapper.deleteById(id);
        cache.evict(SharedCache.ACTIVITY, SharedCache.COUNTS);
    }

    @Override
    public void deleteBatch(List<Integer> ids) {
        activityMapper.deleteBatchByIds(ids);
        cache.evict(SharedCache.ACTIVITY, SharedCache.COUNTS);
    }

    @Override
    public List<HomeCardVO> selectPopular() {
        return cache.get(SharedCache.ACTIVITY, activityMapper::selectPopular);
    }

    @Override
    public List<ActivityVO> selectAll(Activity activity) {
        List<Activity> activityList = activityMapper.selectAll(activity);
        return activityList.stream().map(converter::toView).toList();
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
        return converter.toView(activity);
    }

    @Override
    public PageVO<ActivityVO> selectPage(Activity activity, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Activity> activityList = activityMapper.selectAll(activity);
        PageInfo<Activity> pageInfo = PageInfo.of(activityList);
        return PageVO.convert(pageInfo, converter::toView);
    }

    @Override
    public long selectCount() {
        return activityMapper.selectCount();
    }
}
