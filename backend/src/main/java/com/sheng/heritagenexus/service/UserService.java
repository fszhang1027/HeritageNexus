package com.sheng.heritagenexus.service;

import com.sheng.heritagenexus.dto.UserDTO;
import com.sheng.heritagenexus.entity.Account;
import com.sheng.heritagenexus.entity.User;
import com.sheng.heritagenexus.vo.PageVO;
import com.sheng.heritagenexus.vo.UserVO;

import java.util.List;

public interface UserService {

    void registerUser(UserDTO userDTO);

    PageVO<UserVO> selectPage(UserDTO userDTO, Integer pageNum, Integer pageSize);

    void updateById(UserDTO userDTO);

    void deleteById(Integer id);

    void deleteBatch(List<Integer> ids);

    User login(Account account);

    UserVO selectById(Integer id);

    User selectEntityById(Integer id);

    List<UserVO> selectAll(UserDTO userDTO);

    void updatePassWord(Account account);

    long selectCount();
}
