package com.sheng.heritagenexus.mapper;

import com.sheng.heritagenexus.entity.Activity;
import com.sheng.heritagenexus.entity.Heritage;
import com.sheng.heritagenexus.entity.News;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.time.LocalDateTime;
import java.util.List;

public interface KnowledgeMapper {
    @Select("select id, name, introduce, content from heritage order by id desc")
    List<Heritage> heritage();

    @Select("select id, title, introduce, content from news order by id desc")
    List<News> news();

    @Select("""
        select id, name, start_time, end_time, introduce, content from activity
        where status = '报名中' and start_time > #{now} and end_time > start_time
        order by start_time, id
        """)
    List<Activity> openActivities(@Param("now") LocalDateTime now);
}
