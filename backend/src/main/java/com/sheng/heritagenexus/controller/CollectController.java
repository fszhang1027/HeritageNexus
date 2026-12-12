package com.sheng.heritagenexus.controller;

import com.sheng.heritagenexus.common.audit.OperationLog;

import com.sheng.heritagenexus.dto.PageQuery;

import com.sheng.heritagenexus.common.Result;
import com.sheng.heritagenexus.dto.CollectDTO;
import com.sheng.heritagenexus.entity.Collect;
import com.sheng.heritagenexus.service.CollectService;
import com.sheng.heritagenexus.vo.CollectVO;
import com.sheng.heritagenexus.vo.PageVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/collect")
public class CollectController {

    @Resource(name = "collectServiceImpl")
    private CollectService collectService;

    @OperationLog(module = "活动收藏", action = "新增")
    @PostMapping("/add")
    public Result<Void> add(@RequestBody @Valid CollectDTO dto) {
        collectService.add(dto);
        return Result.success();
    }

    @OperationLog(module = "活动收藏", action = "修改")
    @PutMapping("/update")
    public Result<Void> update(@RequestBody @Valid CollectDTO dto) {
        collectService.updateById(dto);
        return Result.success();
    }

    @OperationLog(module = "活动收藏", action = "删除")
    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable int id) {
        collectService.deleteById(id);
        return Result.success();
    }

    @OperationLog(module = "活动收藏", action = "批量删除")
    @DeleteMapping("/delete/batch")
    public Result<Void> deleteBatch(@RequestBody List<Integer> ids) {
        collectService.deleteBatch(ids);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result<CollectVO> selectById(@PathVariable int id) {
        return Result.success(collectService.selectById(id));
    }

    @GetMapping("/selectAll")
    public Result<List<CollectVO>> selectAll(Collect collect) {
        return Result.success(collectService.selectAll(collect));
    }

    @GetMapping("/selectPage")
    public Result<PageVO<CollectVO>> selectPage(Collect collect,
                                                @Valid PageQuery page) {
        return Result.success(collectService.selectPage(collect, page.getPageNum(), page.getPageSize()));
    }
}
