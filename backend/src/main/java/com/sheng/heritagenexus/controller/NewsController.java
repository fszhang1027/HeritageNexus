package com.sheng.heritagenexus.controller;

import com.sheng.heritagenexus.common.audit.OperationLog;

import com.sheng.heritagenexus.dto.PageQuery;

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

    @OperationLog(module = "文化资讯", action = "新增")
    @PostMapping("/add")
    public Result<Void> add(@RequestBody @Valid NewsDTO dto) {
        newsService.add(dto);
        return Result.success();
    }

    @OperationLog(module = "文化资讯", action = "修改")
    @PutMapping("/update")
    public Result<Void> update(@RequestBody @Valid NewsDTO dto) {
        newsService.updateById(dto);
        return Result.success();
    }

    @OperationLog(module = "文化资讯", action = "删除")
    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable int id) {
        newsService.deleteById(id);
        return Result.success();
    }

    @OperationLog(module = "文化资讯", action = "批量删除")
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
                                             @Valid PageQuery page) {
        return Result.success(newsService.selectPage(news, page.getPageNum(), page.getPageSize()));
    }
}
