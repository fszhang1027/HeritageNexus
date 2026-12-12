package com.sheng.heritagenexus.mapper;

import com.sheng.heritagenexus.entity.Heritage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.sheng.heritagenexus.vo.HomeCardVO;
import java.util.List;
import java.util.Map;

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/18 13:20
 */
@Mapper
public interface HeritageMapper {
    int insert(Heritage heritage);

    void updateById(Heritage heritage);

    void deleteById(Integer id);

    Heritage selectById(Integer id);

    List<HomeCardVO> selectPopular();

    List<Heritage> selectAll(Heritage heritage);

    void updateViews(Integer id);

    long selectCount();

    long selectCountByClassifyId(@Param("classifyId") Integer classifyId);

    List<Map<String, Object>> selectCountGroupByClassifyId();

    void deleteBatchByIds(List<Integer> ids);
}
