package com.sheng.heritagenexus.mapper;

import com.sheng.heritagenexus.entity.Evaluate;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/28 16:20
 */
@Mapper
public interface EvaluateMapper {
    int insert(Evaluate evaluate);

    void updateById(Evaluate evaluate);

    void deleteById(Integer id);

    Evaluate selectById(Integer id);

    List<Evaluate> selectAll(Evaluate evaluate);

    void deleteBatchByIds(List<Integer> ids);
}
