package com.sheng.heritagenexus.mapper;

import java.time.LocalDateTime;
import org.apache.ibatis.annotations.Param;


import com.sheng.heritagenexus.entity.Activity;
import org.apache.ibatis.annotations.Mapper;

import com.sheng.heritagenexus.vo.HomeCardVO;
import java.util.List;

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/20 17:03
 */
@Mapper
public interface ActivityMapper {

    int insert(Activity activity);

    void updateById(Activity activity);

    void deleteById(Integer id);

    Activity selectById(Integer id);

    Activity lockById(Integer id);

    int advanceStatus(@Param("now") LocalDateTime now);

    void refreshEnrollmentCount(Integer id);

    List<HomeCardVO> selectPopular();

    List<Activity> selectAll(Activity activity);

    long selectCount();

    void deleteBatchByIds(List<Integer> ids);
}
