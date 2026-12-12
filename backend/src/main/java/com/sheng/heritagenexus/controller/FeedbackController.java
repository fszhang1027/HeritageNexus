package com.sheng.heritagenexus.controller;

import com.sheng.heritagenexus.common.audit.OperationLog;

import com.sheng.heritagenexus.dto.PageQuery;

import com.sheng.heritagenexus.common.Result;
import com.sheng.heritagenexus.dto.FeedbackDTO;
import com.sheng.heritagenexus.entity.Feedback;
import com.sheng.heritagenexus.service.FeedbackService;
import com.sheng.heritagenexus.vo.FeedbackVO;
import com.sheng.heritagenexus.vo.PageVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {

    @Resource(name = "feedbackServiceImpl")
    private FeedbackService feedbackService;

    @OperationLog(module = "意见反馈", action = "新增")
    @PostMapping("/add")
    public Result<Void> add(@RequestBody @Valid FeedbackDTO dto) {
        feedbackService.add(dto);
        return Result.success();
    }

    @OperationLog(module = "意见反馈", action = "修改")
    @PutMapping("/update")
    public Result<Void> update(@RequestBody @Valid FeedbackDTO dto) {
        feedbackService.updateById(dto);
        return Result.success();
    }

    @OperationLog(module = "意见反馈", action = "删除")
    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable int id) {
        feedbackService.deleteById(id);
        return Result.success();
    }

    @OperationLog(module = "意见反馈", action = "批量删除")
    @DeleteMapping("/delete/batch")
    public Result<Void> deleteBatch(@RequestBody List<Integer> ids) {
        feedbackService.deleteBatch(ids);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result<FeedbackVO> selectById(@PathVariable int id) {
        return Result.success(feedbackService.selectById(id));
    }

    @GetMapping("/selectAll")
    public Result<List<FeedbackVO>> selectAll(Feedback feedback) {
        return Result.success(feedbackService.selectAll(feedback));
    }

    @GetMapping("/selectPage")
    public Result<PageVO<FeedbackVO>> selectPage(Feedback feedback,
                                                 @Valid PageQuery page) {
        return Result.success(feedbackService.selectPage(feedback, page.getPageNum(), page.getPageSize()));
    }
}
