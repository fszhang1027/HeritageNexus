package com.sheng.heritagenexus.controller;

import com.sheng.heritagenexus.common.audit.OperationLog;

import com.sheng.heritagenexus.dto.PageQuery;

import com.sheng.heritagenexus.common.Result;
import com.sheng.heritagenexus.dto.HeritageDTO;
import com.sheng.heritagenexus.entity.Heritage;
import com.sheng.heritagenexus.service.HeritageService;
import com.sheng.heritagenexus.vo.HeritageVO;
import com.sheng.heritagenexus.vo.PageVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import com.sheng.heritagenexus.vo.HomeCardVO;
import java.util.List;

@RestController
@RequestMapping("/heritage")
public class HeritageController {

    @Resource(name = "heritageServiceImpl")
    private HeritageService heritageService;

    @OperationLog(module = "非遗信息", action = "新增")
    @PostMapping("/add")
    public Result<Void> add(@RequestBody @Valid HeritageDTO heritageDTO) {
        heritageService.add(heritageDTO);
        return Result.success();
    }

    @OperationLog(module = "非遗信息", action = "修改")
    @PutMapping("/update")
    public Result<Void> update(@RequestBody @Valid HeritageDTO heritageDTO) {
        heritageService.updateById(heritageDTO);
        return Result.success();
    }

    @OperationLog(module = "非遗信息", action = "删除")
    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable int id) {
        heritageService.deleteById(id);
        return Result.success();
    }

    @OperationLog(module = "非遗信息", action = "批量删除")
    @DeleteMapping("/delete/batch")
    public Result<Void> deleteBatch(@RequestBody List<Integer> ids) {
        heritageService.deleteBatch(ids);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result<HeritageVO> selectById(@PathVariable int id) {
        return Result.success(heritageService.selectById(id));
    }

    @GetMapping("/popular")
    public Result<List<HomeCardVO>> popular() {
        return Result.success(heritageService.selectPopular());
    }

    @GetMapping("/selectAll")
    public Result<List<HeritageVO>> selectAll(Heritage heritage) {
        return Result.success(heritageService.selectAll(heritage));
    }

    @GetMapping("/selectPage")
    public Result<PageVO<HeritageVO>> selectPage(Heritage heritage,
                                                 @Valid PageQuery page) {
        return Result.success(heritageService.selectPage(heritage, page.getPageNum(), page.getPageSize()));
    }

}
