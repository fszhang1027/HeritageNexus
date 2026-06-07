package com.sheng.heritagenexus.controller;

import com.sheng.heritagenexus.common.Result;
import com.sheng.heritagenexus.dto.HeritageDTO;
import com.sheng.heritagenexus.entity.Heritage;
import com.sheng.heritagenexus.service.HeritageService;
import com.sheng.heritagenexus.vo.HeritageVO;
import com.sheng.heritagenexus.vo.PageVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/heritage")
public class HeritageController {

    @Resource(name = "heritageServiceImpl")
    private HeritageService heritageService;

    @PostMapping("/add")
    public Result<Void> add(@RequestBody @Valid HeritageDTO heritageDTO) {
        heritageService.add(heritageDTO);
        return Result.success();
    }

    @PutMapping("/update")
    public Result<Void> update(@RequestBody @Valid HeritageDTO heritageDTO) {
        heritageService.updateById(heritageDTO);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable int id) {
        heritageService.deleteById(id);
        return Result.success();
    }

    @DeleteMapping("/delete/batch")
    public Result<Void> deleteBatch(@RequestBody List<Integer> ids) {
        heritageService.deleteBatch(ids);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result<HeritageVO> selectById(@PathVariable int id) {
        return Result.success(heritageService.selectById(id));
    }

    @GetMapping("/selectAll")
    public Result<List<HeritageVO>> selectAll(Heritage heritage) {
        return Result.success(heritageService.selectAll(heritage));
    }

    @GetMapping("/selectPage")
    public Result<PageVO<HeritageVO>> selectPage(Heritage heritage,
                                                 @RequestParam(defaultValue = "1") Integer pageNum,
                                                 @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(heritageService.selectPage(heritage, pageNum, pageSize));
    }

}
