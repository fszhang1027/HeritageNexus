package com.sheng.heritagenexus.service.impl;

import com.sheng.heritagenexus.common.cache.SharedCache;

import com.sheng.heritagenexus.converter.ActivityConverter;
import com.sheng.heritagenexus.common.auth.SecurityContext;
import java.time.LocalDateTime;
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

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/17 21:49
 */
@Service
public class EnrollServiceImpl implements EnrollService {
    @Resource
    private ActivityConverter converter;

    @Resource
    private SharedCache cache;

    @Resource
    private EnrollMapper enrollMapper;
    @Resource
    private ActivityMapper activityMapper;


    @Override
    @Transactional
    public void add(EnrollDTO dto) {
        int userId = SecurityContext.userId();
        // 同一活动的报名串行检查，取消或拒绝后允许重新报名。
        Activity activity = activityMapper.lockById(dto.getActivityId());
        if (activity == null || !"报名中".equals(activity.getStatus())) {
            throw new CustomException(409, "该活动暂不接受报名");
        }
        LocalDateTime now = LocalDateTime.now();
        if (activity.getEndTime() != null && !now.isBefore(activity.getEndTime())) {
            throw new CustomException(409, "活动已结束");
        }
        if (activity.getStartTime() != null && !now.isBefore(activity.getStartTime())) {
            throw new CustomException(409, "活动已开始，报名已截止");
        }
        if (dto.getName() == null || dto.getName().isBlank() || dto.getPhone() == null || dto.getPhone().isBlank()) {
            throw new CustomException(400, "请填写报名姓名和联系电话");
        }
        if (enrollMapper.selectByUserIdAndActivityId(userId, activity.getId()) != null) {
            throw new CustomException(409, "您已经报名过该活动");
        }
        Enroll enroll = new Enroll();
        enroll.setActivityId(activity.getId());
        enroll.setUserId(userId);
        enroll.setName(dto.getName());
        enroll.setPhone(dto.getPhone());
        enroll.setTime(now);
        enroll.setStatus(Constants.ENROLL_STATUS_WAIT);
        enrollMapper.insert(enroll);
        cache.evict(SharedCache.TREND);
    }

    @Override
    @Transactional
    public void updateById(EnrollDTO dto) {
        boolean passed = Constants.ENROLL_STATUS_PASSED.equals(dto.getStatus());
        if (dto.getId() == null || (!passed && !Constants.ENROLL_STATUS_CONFUSED.equals(dto.getStatus()))) {
            throw new CustomException(400, "请选择通过或拒绝");
        }
        Enroll stored = enrollMapper.selectById(dto.getId());
        if (stored == null || activityMapper.lockById(stored.getActivityId()) == null) {
            throw new CustomException(404, "报名或活动不存在");
        }
        if (enrollMapper.transition(stored.getId(), dto.getStatus(), passed ? null : dto.getReason(), null) != 1) {
            throw new CustomException(409, "报名状态已变化，请刷新");
        }
        if (passed) {
            activityMapper.refreshEnrollmentCount(stored.getActivityId());
        }
        cache.evict(SharedCache.ACTIVITY, SharedCache.COUNTS, SharedCache.TREND);
    }

    @Override
    public void cancel(Integer id) {
        if (enrollMapper.transition(id, Constants.ENROLL_STATUS_CANCELED, null, SecurityContext.userId()) != 1) {
            throw new CustomException(409, "只能取消本人待审核的报名");
        }
        cache.evict(SharedCache.TREND);
    }

    @Override
    @Transactional
    public void deleteById(Integer id) {
        deleteBatch(List.of(id));
    }

    @Override
    @Transactional
    public void deleteBatch(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        // 按主键顺序加锁，避免批量操作以不同顺序锁住相同的活动。
        List<Integer> activities = enrollMapper.selectActivityIds(ids);
        activities.forEach(activityMapper::lockById);
        enrollMapper.deleteBatchByIds(ids);
        activities.forEach(activityMapper::refreshEnrollmentCount);
        cache.evict(SharedCache.ACTIVITY, SharedCache.COUNTS, SharedCache.TREND);
    }

    @Override
    public List<EnrollVO> selectAll(Enroll enroll){
        List<Enroll> enrollList = enrollMapper.selectAll(enroll);
        return enrollList.stream().map(converter::toView).toList();
    }

    @Override
    public EnrollVO selectById(Integer id){
        Enroll enroll = enrollMapper.selectById(id);
        if (enroll == null) {
            return null;
        }
        return converter.toView(enroll);
    }

    @Override
    public PageVO<EnrollVO> selectPage(Enroll enroll, Integer pageNum, Integer pageSize){
        if (!SecurityContext.isAdmin()) {
            enroll.setUserId(SecurityContext.userId());
        }
        PageHelper.startPage(pageNum, pageSize);
        List<Enroll> enrollList = enrollMapper.selectAll(enroll);
        PageInfo<Enroll> pageInfo = PageInfo.of(enrollList);
        return PageVO.convert(pageInfo, converter::toView);
    }

    @Override
    public long selectCountByStatus(String status){
        return enrollMapper.selectCountByStatus(status);
    }

}
