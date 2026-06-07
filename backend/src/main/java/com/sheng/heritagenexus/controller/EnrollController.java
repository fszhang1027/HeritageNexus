package com.sheng.heritagenexus.controller;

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

    @PostMapping("/add")
    public Result<Void> add(@RequestBody @Valid EnrollDTO dto) {
        enrollService.add(dto);
        return Result.success();
    }

    @PutMapping("/update")
    public Result<Void> update(@RequestBody @Valid EnrollDTO dto) {
        enrollService.updateById(dto);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable int id) {
        enrollService.deleteById(id);
        return Result.success();
    }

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
                                               @RequestParam(defaultValue = "1") Integer pageNum,
                                               @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(enrollService.selectPage(enroll, pageNum, pageSize));
    }
}
