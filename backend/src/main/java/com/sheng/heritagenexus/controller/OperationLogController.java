package com.sheng.heritagenexus.controller;

import com.sheng.heritagenexus.dto.PageQuery;
import javax.validation.Valid;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.sheng.heritagenexus.common.Result;
import com.sheng.heritagenexus.entity.OperationRecord;
import com.sheng.heritagenexus.mapper.OperationLogMapper;
import com.sheng.heritagenexus.vo.PageVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/operationLog")
@RequiredArgsConstructor
public class OperationLogController {
    private final OperationLogMapper mapper;

    @GetMapping("/selectPage")
    public Result<PageVO<OperationRecord>> selectPage(
            @RequestParam(defaultValue = "") String keyword, @RequestParam(required = false) Boolean success,
            @Valid PageQuery page) {
        if (keyword.length() > 100) {
            return Result.error(400, "查询条件超出范围");
        }
        PageHelper.startPage(page.getPageNum(), page.getPageSize());
        return Result.success(PageVO.from(PageInfo.of(mapper.search(keyword.trim(), success))));
    }
}
