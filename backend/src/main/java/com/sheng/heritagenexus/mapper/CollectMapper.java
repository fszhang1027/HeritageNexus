package com.sheng.heritagenexus.mapper;

import com.sheng.heritagenexus.entity.Collect;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/29 22:16
 */
@Mapper
public interface CollectMapper {
    int insert(Collect collect);

    void updateById(Collect collect);

    void deleteById(Integer id);

    Collect selectById(Integer id);

    List<Collect> selectAll(Collect collect);

    Collect selectByActivityIdAndUserId(@Param("activityId") Integer activityId, @Param("userId") Integer userId);

    void deleteBatchByIds(List<Integer> ids);
}
