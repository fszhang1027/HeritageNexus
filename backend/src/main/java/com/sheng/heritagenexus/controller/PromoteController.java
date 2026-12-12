package com.sheng.heritagenexus.controller;

import com.sheng.heritagenexus.common.audit.OperationLog;

import com.sheng.heritagenexus.vo.PopularVideoVO;

import com.sheng.heritagenexus.dto.PageQuery;

import com.sheng.heritagenexus.common.Result;
import com.sheng.heritagenexus.dto.PromoteDTO;
import com.sheng.heritagenexus.entity.Promote;
import com.sheng.heritagenexus.service.PromoteService;
import com.sheng.heritagenexus.vo.PageVO;
import com.sheng.heritagenexus.vo.PromoteVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/promote")
public class PromoteController {

    @Resource(name = "promoteServiceImpl")
    private PromoteService promoteService;

    @OperationLog(module = "宣传视频", action = "新增")
    @PostMapping("/add")
    public Result<Void> add(@RequestBody @Valid PromoteDTO dto) {
        promoteService.add(dto);
        return Result.success();
    }

    @OperationLog(module = "宣传视频", action = "修改")
    @PutMapping("/update")
    public Result<Void> update(@RequestBody @Valid PromoteDTO dto) {
        promoteService.updateById(dto);
        return Result.success();
    }

    @OperationLog(module = "宣传视频", action = "删除")
    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable int id) {
        promoteService.deleteById(id);
        return Result.success();
    }

    @OperationLog(module = "宣传视频", action = "批量删除")
    @DeleteMapping("/delete/batch")
    public Result<Void> deleteBatch(@RequestBody List<Integer> ids) {
        promoteService.deleteBatch(ids);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result<PromoteVO> selectById(@PathVariable int id) {
        return Result.success(promoteService.selectById(id));
    }

    @GetMapping("/selectAll")
    public Result<List<PromoteVO>> selectAll(Promote promote) {
        return Result.success(promoteService.selectAll(promote));
    }

    @GetMapping("/selectPage")
    public Result<PageVO<PromoteVO>> selectPage(Promote promote,
                                                @Valid PageQuery page) {
        return Result.success(promoteService.selectPage(promote, page.getPageNum(), page.getPageSize()));
    }

    @GetMapping("/popular")
    public Result<List<PopularVideoVO>> popular() {
        return Result.success(promoteService.selectPopular());
    }
}
