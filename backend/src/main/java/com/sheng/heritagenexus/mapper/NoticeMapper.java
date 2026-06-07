package com.sheng.heritagenexus.mapper;

import com.sheng.heritagenexus.entity.Notice;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/11 22:52
 */
@Mapper
public interface NoticeMapper {

    int insert(Notice notice);

    void updateById(Notice notice);

    void deleteById(Integer id);

    Notice selectById(Integer id);

    List<Notice> selectAll(Notice notice);

    void deleteBatchByIds(List<Integer> ids);
}
