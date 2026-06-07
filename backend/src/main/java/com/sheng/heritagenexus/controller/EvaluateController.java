package com.sheng.heritagenexus.controller;

import com.sheng.heritagenexus.common.Result;
import com.sheng.heritagenexus.dto.EvaluateDTO;
import com.sheng.heritagenexus.entity.Evaluate;
import com.sheng.heritagenexus.service.EvaluateService;
import com.sheng.heritagenexus.vo.EvaluateVO;
import com.sheng.heritagenexus.vo.PageVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/evaluate")
public class EvaluateController {

    @Resource(name = "evaluateServiceImpl")
    private EvaluateService evaluateService;

    @PostMapping("/add")
    public Result<Void> add(@RequestBody @Valid EvaluateDTO dto) {
        evaluateService.add(dto);
        return Result.success();
    }

    @PutMapping("/update")
    public Result<Void> update(@RequestBody @Valid EvaluateDTO dto) {
        evaluateService.updateById(dto);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable int id) {
        evaluateService.deleteById(id);
        return Result.success();
    }

    @DeleteMapping("/delete/batch")
    public Result<Void> deleteBatch(@RequestBody List<Integer> ids) {
        evaluateService.deleteBatch(ids);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result<EvaluateVO> selectById(@PathVariable int id) {
        return Result.success(evaluateService.selectById(id));
    }

    @GetMapping("/selectAll")
    public Result<List<EvaluateVO>> selectAll(Evaluate evaluate) {
        return Result.success(evaluateService.selectAll(evaluate));
    }

    @GetMapping("/selectPage")
    public Result<PageVO<EvaluateVO>> selectPage(Evaluate evaluate,
                                                 @RequestParam(defaultValue = "1") Integer pageNum,
                                                 @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(evaluateService.selectPage(evaluate, pageNum, pageSize));
    }
}
