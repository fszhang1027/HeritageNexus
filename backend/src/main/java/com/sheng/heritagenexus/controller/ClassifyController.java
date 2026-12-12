package com.sheng.heritagenexus.controller;

import com.sheng.heritagenexus.common.audit.OperationLog;

import com.sheng.heritagenexus.dto.PageQuery;

import com.sheng.heritagenexus.common.Result;
import com.sheng.heritagenexus.dto.ClassifyDTO;
import com.sheng.heritagenexus.entity.Classify;
import com.sheng.heritagenexus.service.ClassifyService;
import com.sheng.heritagenexus.vo.ClassifyVO;
import com.sheng.heritagenexus.vo.PageVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/classify")
public class ClassifyController {

    @Resource(name = "classifyServiceImpl")
    private ClassifyService classifyService;

    @OperationLog(module = "非遗分类", action = "新增")
    @PostMapping("/add")
    public Result<Void> add(@RequestBody @Valid ClassifyDTO dto) {
        classifyService.add(dto);
        return Result.success();
    }

    @OperationLog(module = "非遗分类", action = "修改")
    @PutMapping("/update")
    public Result<Void> update(@RequestBody @Valid ClassifyDTO dto) {
        classifyService.updateById(dto);
        return Result.success();
    }

    @OperationLog(module = "非遗分类", action = "删除")
    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable int id) {
        classifyService.deleteById(id);
        return Result.success();
    }

    @OperationLog(module = "非遗分类", action = "批量删除")
    @DeleteMapping("/delete/batch")
    public Result<Void> deleteBatch(@RequestBody List<Integer> ids) {
        classifyService.deleteBatch(ids);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result<ClassifyVO> selectById(@PathVariable int id) {
        return Result.success(classifyService.selectById(id));
    }

    @GetMapping("/selectAll")
    public Result<List<ClassifyVO>> selectAll(Classify classify) {
        return Result.success(classifyService.selectAll(classify));
    }

    @GetMapping("/selectPage")
    public Result<PageVO<ClassifyVO>> selectPage(Classify classify,
                                                 @Valid PageQuery page) {
        return Result.success(classifyService.selectPage(classify, page.getPageNum(), page.getPageSize()));
    }
}
