package com.sheng.heritagenexus.mapper;

import com.sheng.heritagenexus.entity.Enroll;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.MapKey;

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/17 21:44
 */
@Mapper
public interface EnrollMapper {
    int insert(Enroll enroll);

    int transition(@Param("id") Integer id, @Param("status") String status,
                   @Param("reason") String reason, @Param("owner") Integer owner);

    List<Integer> selectActivityIds(@Param("ids") List<Integer> ids);

    Enroll selectById(Integer id);

    List<Enroll> selectAll(Enroll enroll);

    Enroll selectByUserIdAndActivityId(@Param("userId") Integer userId, @Param("activityId") Integer activityId);

    long selectCountByStatus(@Param("status") String status);


    @MapKey("day")
    Map<String, Map<String, Object>> selectCountGroupByDays(@Param("start") String start, @Param("end") String end,
                                                       @Param("passed") String passedStatus, @Param("wait") String waitStatus);

    void deleteBatchByIds(List<Integer> ids);
}
