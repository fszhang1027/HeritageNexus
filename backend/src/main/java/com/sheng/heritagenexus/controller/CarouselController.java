package com.sheng.heritagenexus.controller;

import com.sheng.heritagenexus.common.Result;
import com.sheng.heritagenexus.dto.CarouselDTO;
import com.sheng.heritagenexus.entity.Carousel;
import com.sheng.heritagenexus.service.CarouselService;
import com.sheng.heritagenexus.vo.CarouselVO;
import com.sheng.heritagenexus.vo.PageVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/carousel")
public class CarouselController {

    @Resource(name = "carouselServiceImpl")
    private CarouselService carouselService;

    @PostMapping("/add")
    public Result<Void> add(@RequestBody @Valid CarouselDTO dto) {
        carouselService.add(dto);
        return Result.success();
    }

    @PutMapping("/update")
    public Result<Void> update(@RequestBody @Valid CarouselDTO dto) {
        carouselService.updateById(dto);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable int id) {
        carouselService.deleteById(id);
        return Result.success();
    }

    @DeleteMapping("/delete/batch")
    public Result<Void> deleteBatch(@RequestBody List<Integer> ids) {
        carouselService.deleteBatch(ids);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result<CarouselVO> selectById(@PathVariable int id) {
        return Result.success(carouselService.selectById(id));
    }

    @GetMapping("/selectAll")
    public Result<List<CarouselVO>> selectAll(Carousel carousel) {
        return Result.success(carouselService.selectAll(carousel));
    }

    @GetMapping("/selectPage")
    public Result<PageVO<CarouselVO>> selectPage(Carousel carousel,
                                                 @RequestParam(defaultValue = "1") Integer pageNum,
                                                 @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(carouselService.selectPage(carousel, pageNum, pageSize));
    }
}
