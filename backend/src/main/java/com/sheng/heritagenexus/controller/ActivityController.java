package com.sheng.heritagenexus.controller;

import com.sheng.heritagenexus.common.Result;
import com.sheng.heritagenexus.dto.ActivityDTO;
import com.sheng.heritagenexus.entity.Activity;
import com.sheng.heritagenexus.service.ActivityService;
import com.sheng.heritagenexus.vo.ActivityVO;
import com.sheng.heritagenexus.vo.PageVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/activity")
public class ActivityController {

    @Resource(name = "activityServiceImpl")
    private ActivityService activityService;

    @PostMapping("/add")
    public Result<Void> add(@RequestBody @Valid ActivityDTO activityDTO) {
        activityService.add(activityDTO);
        return Result.success();
    }

    @PutMapping("/update")
    public Result<Void> update(@RequestBody @Valid ActivityDTO activityDTO) {
        activityService.updateById(activityDTO);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable int id) {
        activityService.deleteById(id);
        return Result.success();
    }

    @DeleteMapping("/delete/batch")
    public Result<Void> deleteBatch(@RequestBody List<Integer> ids) {
        activityService.deleteBatch(ids);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result<ActivityVO> selectById(@PathVariable int id) {
        return Result.success(activityService.selectById(id));
    }

    @GetMapping("/selectAll")
    public Result<List<ActivityVO>> selectAll(Activity activity) {
        return Result.success(activityService.selectAll(activity));
    }

    @GetMapping("/selectPage")
    public Result<PageVO<ActivityVO>> selectPage(Activity activity,
                                                 @RequestParam(defaultValue = "1") Integer pageNum,
                                                 @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(activityService.selectPage(activity, pageNum, pageSize));
    }

}
