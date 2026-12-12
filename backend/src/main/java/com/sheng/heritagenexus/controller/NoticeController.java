package com.sheng.heritagenexus.controller;

import com.sheng.heritagenexus.common.audit.OperationLog;

import com.sheng.heritagenexus.dto.PageQuery;

import com.sheng.heritagenexus.common.Result;
import com.sheng.heritagenexus.dto.NoticeDTO;
import com.sheng.heritagenexus.entity.Notice;
import com.sheng.heritagenexus.service.NoticeService;
import com.sheng.heritagenexus.vo.NoticeVO;
import com.sheng.heritagenexus.vo.PageVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/notice")
public class NoticeController {

    @Resource(name = "noticeServiceImpl")
    private NoticeService noticeService;

    @OperationLog(module = "系统公告", action = "新增")
    @PostMapping("/add")
    public Result<Void> add(@RequestBody @Valid NoticeDTO dto) {
        noticeService.add(dto);
        return Result.success();
    }

    @OperationLog(module = "系统公告", action = "修改")
    @PutMapping("/update")
    public Result<Void> update(@RequestBody @Valid NoticeDTO dto) {
        noticeService.updateById(dto);
        return Result.success();
    }

    @OperationLog(module = "系统公告", action = "删除")
    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable int id) {
        noticeService.deleteById(id);
        return Result.success();
    }

    @OperationLog(module = "系统公告", action = "批量删除")
    @DeleteMapping("/delete/batch")
    public Result<Void> deleteBatch(@RequestBody List<Integer> ids) {
        noticeService.deleteBatch(ids);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result<NoticeVO> selectById(@PathVariable int id) {
        return Result.success(noticeService.selectById(id));
    }

    @GetMapping("/selectAll")
    public Result<List<NoticeVO>> selectAll(Notice notice) {
        return Result.success(noticeService.selectAll(notice));
    }

    @GetMapping("/selectPage")
    public Result<PageVO<NoticeVO>> selectPage(Notice notice,
                                               @Valid PageQuery page) {
        return Result.success(noticeService.selectPage(notice, page.getPageNum(), page.getPageSize()));
    }
}
