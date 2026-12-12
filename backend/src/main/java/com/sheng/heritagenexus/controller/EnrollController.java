package com.sheng.heritagenexus.controller;

import com.sheng.heritagenexus.common.audit.OperationLog;

import com.sheng.heritagenexus.dto.PageQuery;

import com.sheng.heritagenexus.common.Result;
import com.sheng.heritagenexus.dto.EnrollDTO;
import com.sheng.heritagenexus.entity.Enroll;
import com.sheng.heritagenexus.service.EnrollService;
import com.sheng.heritagenexus.vo.EnrollVO;
import com.sheng.heritagenexus.vo.PageVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/enroll")
public class EnrollController {

    @Resource(name = "enrollServiceImpl")
    private EnrollService enrollService;

    @OperationLog(module = "活动报名", action = "新增")
    @PostMapping("/add")
    public Result<Void> add(@RequestBody @Valid EnrollDTO dto) {
        enrollService.add(dto);
        return Result.success();
    }

    @OperationLog(module = "活动报名", action = "修改")
    @PutMapping("/update")
    public Result<Void> update(@RequestBody @Valid EnrollDTO dto) {
        enrollService.updateById(dto);
        return Result.success();
    }

    @OperationLog(module = "活动报名", action = "取消报名")
    @PutMapping("/cancel/{id}")
    public Result<Void> cancel(@PathVariable Integer id) {
        enrollService.cancel(id);
        return Result.success();
    }

    @OperationLog(module = "活动报名", action = "删除")
    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable int id) {
        enrollService.deleteById(id);
        return Result.success();
    }

    @OperationLog(module = "活动报名", action = "批量删除")
    @DeleteMapping("/delete/batch")
    public Result<Void> deleteBatch(@RequestBody List<Integer> ids) {
        enrollService.deleteBatch(ids);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result<EnrollVO> selectById(@PathVariable int id) {
        return Result.success(enrollService.selectById(id));
    }

    @GetMapping("/selectAll")
    public Result<List<EnrollVO>> selectAll(Enroll enroll) {
        return Result.success(enrollService.selectAll(enroll));
    }

    @GetMapping("/selectPage")
    public Result<PageVO<EnrollVO>> selectPage(Enroll enroll,
                                               @Valid PageQuery page) {
        return Result.success(enrollService.selectPage(enroll, page.getPageNum(), page.getPageSize()));
    }
}
