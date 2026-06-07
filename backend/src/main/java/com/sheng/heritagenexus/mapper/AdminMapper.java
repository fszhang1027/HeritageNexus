package com.sheng.heritagenexus.mapper;

import com.sheng.heritagenexus.entity.Admin;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/4 16:46
 */
@Mapper
public interface AdminMapper {

    //  添加管理员
    void insert(Admin admin);

    //  根据管理员账号查询管理员信息
    Admin selectByUserName(@Param("userName") String userName);

    //  查询所有的管理员
    List<Admin> selectAll(Admin admin);

    //  更新管理员数据
    void updateById(Admin admin);

    //  删除管理员
    void deleteById(Integer id);

    Admin selectById(Integer id);

    void deleteBatchByIds(List<Integer> ids);
}
