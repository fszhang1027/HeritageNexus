package com.sheng.heritagenexus.service;

import com.sheng.heritagenexus.dto.ActivityDTO;
import com.sheng.heritagenexus.entity.Activity;
import com.sheng.heritagenexus.vo.ActivityVO;
import com.sheng.heritagenexus.vo.PageVO;

import com.sheng.heritagenexus.vo.HomeCardVO;
import java.util.List;

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/20 17:03
 */
public interface ActivityService {

    void add (ActivityDTO activityDTO);

    void updateById(ActivityDTO activityDTO);

    void deleteById(Integer id);

    void deleteBatch(List<Integer> ids);

    List<HomeCardVO> selectPopular();

    List<ActivityVO> selectAll(Activity activity);

    ActivityVO selectById(Integer id);

    PageVO<ActivityVO> selectPage(Activity activity, Integer pageNum, Integer pageSize);

    long selectCount();
}
