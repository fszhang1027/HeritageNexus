package com.sheng.heritagenexus.mapper;

import com.sheng.heritagenexus.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author 张福生
 * @version 1.0
 * @data 2026/1/14 16:27
 */
@Mapper
public interface UserMapper {
    //  添加用户
    void insert(User user);

    //  根据用户账号查询用户信息
    User selectByUserName(@Param("userName") String userName);

    //  查询所有的用户
    List<User> selectAll(User user);

    //  更新用户数据
    void updateById(User user);

    //  删除用户
    void deleteById(Integer id);

    User selectById(Integer id);

    long selectCount();

    void deleteBatchByIds(List<Integer> ids);
}
