package com.sheng.heritagenexus.mapper;

import com.sheng.heritagenexus.common.Constants;
import com.sheng.heritagenexus.entity.Enroll;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/17 21:44
 */
@Mapper
public interface EnrollMapper {
    int insert(Enroll enroll);

    void updateById(Enroll enroll);

    void deleteById(Integer id);

    Enroll selectById(Integer id);

    List<Enroll> selectAll(Enroll enroll);

    Enroll selectByUserIdAndActivityId(@Param("userId") Integer userId, @Param("activityId") Integer activityId);

    long selectCountByStatus(@Param("status") String status);

    long selectCountByDayAndStatus(@Param("day") String day, @Param("passed") String passedStatus, @Param("wait") String waitStatus);

    void deleteBatchByIds(List<Integer> ids);
}
