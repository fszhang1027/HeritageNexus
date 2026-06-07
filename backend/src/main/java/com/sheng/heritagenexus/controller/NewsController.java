package com.sheng.heritagenexus.controller;

import com.sheng.heritagenexus.common.Result;
import com.sheng.heritagenexus.dto.NewsDTO;
import com.sheng.heritagenexus.entity.News;
import com.sheng.heritagenexus.service.NewsService;
import com.sheng.heritagenexus.vo.NewsVO;
import com.sheng.heritagenexus.vo.PageVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/news")
public class NewsController {

    @Resource(name = "newsServiceImpl")
    private NewsService newsService;

    @PostMapping("/add")
    public Result<Void> add(@RequestBody @Valid NewsDTO dto) {
        newsService.add(dto);
        return Result.success();
    }

    @PutMapping("/update")
    public Result<Void> update(@RequestBody @Valid NewsDTO dto) {
        newsService.updateById(dto);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable int id) {
        newsService.deleteById(id);
        return Result.success();
    }

    @DeleteMapping("/delete/batch")
    public Result<Void> deleteBatch(@RequestBody List<Integer> ids) {
        newsService.deleteBatch(ids);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result<NewsVO> selectById(@PathVariable int id) {
        return Result.success(newsService.selectById(id));
    }

    @GetMapping("/selectAll")
    public Result<List<NewsVO>> selectAll(News news) {
        return Result.success(newsService.selectAll(news));
    }

    @GetMapping("/selectPage")
    public Result<PageVO<NewsVO>> selectPage(News news,
                                             @RequestParam(defaultValue = "1") Integer pageNum,
                                             @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(newsService.selectPage(news, pageNum, pageSize));
    }
}
