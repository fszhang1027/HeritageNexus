package com.sheng.heritagenexus.controller;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Dict;
import com.sheng.heritagenexus.common.Constants;
import com.sheng.heritagenexus.common.Result;
import com.sheng.heritagenexus.service.ActivityService;
import com.sheng.heritagenexus.service.ClassifyService;
import com.sheng.heritagenexus.service.EnrollService;
import com.sheng.heritagenexus.service.HeritageService;
import com.sheng.heritagenexus.service.UserService;
import com.sheng.heritagenexus.vo.ClassifyVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@RestController
public class DashboardController {

    @Resource(name = "heritageServiceImpl")
    private HeritageService heritageService;
    @Resource(name = "activityServiceImpl")
    private ActivityService activityService;
    @Resource(name = "userServiceImpl")
    private UserService userService;
    @Resource(name = "enrollServiceImpl")
    private EnrollService enrollService;
    @Resource(name = "classifyServiceImpl")
    private ClassifyService classifyService;

    @GetMapping("/dataCount")
    public Result<Dict> dataCount () {
        long heritageCount = heritageService.selectCount();
        long activityCount = activityService.selectCount();
        long userCount = userService.selectCount();
        long enrollCount = enrollService.selectCountByStatus(Constants.ENROLL_STATUS_PASSED);
        Dict dict = Dict.create()
                .set("heritage", heritageCount)
                .set("user", userCount)
                .set("activity", activityCount)
                .set("enroll", enrollCount);
        return Result.success(dict);
    }

    @GetMapping("/selectLine")
    public Result<Dict> selectLine() {
        Date date = new Date();
        DateTime start = DateUtil.offsetDay(date, -7);
        List<String> dateList = DateUtil.rangeToList(start, date, DateField.DAY_OF_YEAR).stream()
                .map(DateUtil::formatDate)
                .sorted()
                .map(d -> d.substring(5)).toList();
        List<Long> countList = new ArrayList<>();
        for (String day : dateList) {
            long count = enrollService.selectCountByDayAndStatus(day);
            countList.add(count);
        }
        Dict dict = Dict.create().set("date", dateList).set("count", countList);
        return Result.success(dict);
    }

    @GetMapping("/selectPie")
    public Result<List<Dict>> selectPie() {
        List<ClassifyVO> classifyList = classifyService.selectAll(null);
        List<Dict> dictList = new ArrayList<>();
        for (ClassifyVO classify : classifyList) {
            long count = heritageService.selectCountByClassifyId(classify.getId());
            Dict dict = Dict.create().set("name", classify.getName()).set("value", count);
            dictList.add(dict);
        }
        return Result.success(dictList);
    }
}
