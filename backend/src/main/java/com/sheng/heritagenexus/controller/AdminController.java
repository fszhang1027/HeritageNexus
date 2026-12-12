package com.sheng.heritagenexus.controller;

import com.sheng.heritagenexus.common.audit.OperationLog;

import com.sheng.heritagenexus.dto.PageQuery;

import com.sheng.heritagenexus.common.Result;
import com.sheng.heritagenexus.dto.AdminDTO;
import com.sheng.heritagenexus.service.AdminService;
import com.sheng.heritagenexus.vo.AdminVO;
import com.sheng.heritagenexus.vo.PageVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Resource(name = "adminServiceImpl")
    private AdminService adminService;

    @OperationLog(module = "管理员", action = "新增")
    @PostMapping("/add")
    public Result<Void> add(@RequestBody @Valid AdminDTO adminDTO) {
        adminService.add(adminDTO);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result<AdminVO> selectById(@PathVariable Integer id) {
        return Result.success(adminService.selectById(id));
    }

    @GetMapping("/selectAll")
    public Result<List<AdminVO>> selectAll(AdminDTO adminDTO) {
        return Result.success(adminService.selectAll(adminDTO));
    }

    @GetMapping("/selectPage")
    public Result<PageVO<AdminVO>> selectPage(AdminDTO adminDTO,
                                              @Valid PageQuery page) {
        return Result.success(adminService.selectPage(adminDTO, page.getPageNum(), page.getPageSize()));
    }

    @OperationLog(module = "管理员", action = "修改")
    @PutMapping("/update")
    public Result<Void> update(@RequestBody @Valid AdminDTO adminDTO) {
        adminService.updateById(adminDTO);
        return Result.success();
    }

    @OperationLog(module = "管理员", action = "删除")
    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        adminService.deleteById(id);
        return Result.success();
    }

    @OperationLog(module = "管理员", action = "批量删除")
    @DeleteMapping("/delete/batch")
    public Result<Void> deleteBatch(@RequestBody List<Integer> ids) {
        adminService.deleteBatch(ids);
        return Result.success();
    }

}
