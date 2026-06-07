package com.sheng.heritagenexus.mapper;

import com.sheng.heritagenexus.entity.Classify;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/17 21:44
 */
@Mapper
public interface ClassifyMapper {
    int insert(Classify classify);

    void updateById(Classify classify);

    void deleteById(Integer id);

    Classify selectById(Integer id);

    List<Classify> selectAll(Classify classify);

    void deleteBatchByIds(List<Integer> ids);
}
