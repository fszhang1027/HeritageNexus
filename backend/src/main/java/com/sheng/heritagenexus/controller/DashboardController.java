package com.sheng.heritagenexus.controller;

import com.sheng.heritagenexus.common.cache.SharedCache;

import cn.hutool.core.lang.Dict;
import com.sheng.heritagenexus.common.Constants;
import com.sheng.heritagenexus.common.Result;
import com.sheng.heritagenexus.mapper.EnrollMapper;
import com.sheng.heritagenexus.mapper.HeritageMapper;
import com.sheng.heritagenexus.service.ActivityService;
import com.sheng.heritagenexus.service.ClassifyService;
import com.sheng.heritagenexus.service.EnrollService;
import com.sheng.heritagenexus.service.HeritageService;
import com.sheng.heritagenexus.service.UserService;
import com.sheng.heritagenexus.vo.ClassifyVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
public class DashboardController {

    @Resource
    private SharedCache cache;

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
    @Resource
    private EnrollMapper enrollMapper;
    @Resource
    private HeritageMapper heritageMapper;

    @GetMapping("/dataCount")
    public Result<Dict> dataCount () {
        return Result.success(cache.get(SharedCache.COUNTS, this::loadDataCount));
    }

    private Dict loadDataCount() {
        long heritageCount = heritageService.selectCount();
        long activityCount = activityService.selectCount();
        long userCount = userService.selectCount();
        long enrollCount = enrollService.selectCountByStatus(Constants.ENROLL_STATUS_PASSED);
        Dict dict = Dict.create()
                .set("heritage", heritageCount)
                .set("user", userCount)
                .set("activity", activityCount)
                .set("enroll", enrollCount);
        return dict;
    }

    @GetMapping("/selectLine")
    public Result<Dict> selectLine() {
        return Result.success(cache.get(SharedCache.TREND, this::loadSelectLine));
    }

    private Dict loadSelectLine() {
        LocalDate today = LocalDate.now();
        LocalDate start = today.minusDays(6);
        LocalDate end = today.plusDays(1);
        List<String> days = start.datesUntil(end).map(LocalDate::toString).toList();
        Map<String, Map<String, Object>> totals = enrollMapper.selectCountGroupByDays(
                start + " 00:00:00", end + " 00:00:00",
                Constants.ENROLL_STATUS_PASSED, Constants.ENROLL_STATUS_WAIT);
        List<Long> counts = days.stream().map(day -> {
            var row = totals.get(day);
            return row == null ? 0L : ((Number) row.get("count")).longValue();
        }).toList();
        List<String> labels = days.stream().map(day -> day.substring(5)).toList();
        return Dict.create().set("date", labels).set("count", counts);
    }

    @GetMapping("/selectPie")
    public Result<List<Dict>> selectPie() {
        return Result.success(cache.get(SharedCache.PIE, this::loadSelectPie));
    }

    private List<Dict> loadSelectPie() {
        List<ClassifyVO> classifyList = classifyService.selectAll(null);

        // 一次查询所有分类的计数，避免 N+1 问题
        List<Map<String, Object>> countList = heritageMapper.selectCountGroupByClassifyId();
        Map<Integer, Long> countMap = countList.stream()
                .filter(row -> row.get("classify_id") != null)
                .collect(Collectors.toMap(
                        m -> ((Number) m.get("classify_id")).intValue(),
                        m -> ((Number) m.get("count")).longValue()
                ));

        List<Dict> dictList = classifyList.stream()
                .map(classify -> Dict.create()
                        .set("name", classify.getName())
                        .set("value", countMap.getOrDefault(classify.getId(), 0L)))
                .collect(Collectors.toList());

        return dictList;
    }
}
