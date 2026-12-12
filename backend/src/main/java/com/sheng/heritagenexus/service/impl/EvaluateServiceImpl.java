package com.sheng.heritagenexus.service.impl;

import com.sheng.heritagenexus.common.Constants;
import com.sheng.heritagenexus.common.exception.CustomException;
import com.sheng.heritagenexus.mapper.ActivityMapper;
import com.sheng.heritagenexus.mapper.EnrollMapper;
import org.springframework.transaction.annotation.Transactional;

import com.sheng.heritagenexus.common.auth.SecurityContext;

import com.sheng.heritagenexus.converter.ActivityConverter;
import java.time.LocalDateTime;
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

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/28 16:21
 */
@Service
public class EvaluateServiceImpl implements EvaluateService {
    
    @Resource
    private ActivityConverter converter;

    @Resource
    private EvaluateMapper evaluateMapper;
    @Resource
    private ActivityMapper activityMapper;
    @Resource
    private EnrollMapper enrollMapper;

    @Override
    @Transactional
    public void add(EvaluateDTO dto) {
        int userId = SecurityContext.userId();
        Integer activityId = dto.getActivityId();
        if (activityId == null) throw new CustomException(400, "请选择活动");
        if (activityMapper.lockById(activityId) == null) throw new CustomException(404, "活动不存在");
        var enrollment = enrollMapper.selectByUserIdAndActivityId(userId, activityId);
        if (enrollment == null || !Constants.ENROLL_STATUS_PASSED.equals(enrollment.getStatus())) {
            throw new CustomException(409, "报名审核通过后才能评价");
        }
        if (evaluateMapper.countForActivity(userId, activityId) > 0) {
            throw new CustomException(409, "已评价过该活动，请到我的评价中编辑");
        }
        Evaluate evaluate = new Evaluate();
        evaluate.setContent(dto.getContent().trim());
        evaluate.setActivityId(activityId);
        evaluate.setUserId(userId);
        evaluate.setTime(LocalDateTime.now());
        evaluateMapper.insert(evaluate);
    }

    @Override
    public void updateById(EvaluateDTO dto){
        Evaluate stored = evaluateMapper.selectById(dto.getId());
        if (stored == null) throw new CustomException(404, "评价不存在");
        SecurityContext.checkOwner(stored.getUserId());
        Evaluate evaluate = new Evaluate();
        evaluate.setId(stored.getId());
        evaluate.setContent(dto.getContent().trim());
        evaluateMapper.updateById(evaluate);
    }

    @Override
    public void deleteById(Integer id){
        if (!SecurityContext.isAdmin()) {
            Evaluate stored = evaluateMapper.selectById(id);
            SecurityContext.checkOwner(stored == null ? null : stored.getUserId());
        }
        evaluateMapper.deleteById(id);
    }

    @Override
    public void deleteBatch(List<Integer> ids){
        evaluateMapper.deleteBatchByIds(ids);
    }

    @Override
    public List<EvaluateVO> selectAll(Evaluate evaluate){
        List<Evaluate> evaluateList = evaluateMapper.selectAll(evaluate);
        return evaluateList.stream().map(converter::toView).toList();
    }

    @Override
    public EvaluateVO selectById(Integer id){
        Evaluate evaluate = evaluateMapper.selectById(id);
        if (evaluate == null) {
            return null;
        }
        return converter.toView(evaluate);
    }

    @Override
    public PageVO<EvaluateVO> selectPage(Evaluate evaluate, Integer pageNum, Integer pageSize){
        if (!SecurityContext.isAdmin() && evaluate.getActivityId() == null) {
            evaluate.setUserId(SecurityContext.userId());
        }
        PageHelper.startPage(pageNum, pageSize);
        List<Evaluate> evaluateList = evaluateMapper.selectAll(evaluate);
        PageInfo<Evaluate> pageInfo = PageInfo.of(evaluateList);
        return PageVO.convert(pageInfo, converter::toView);
    }

}
