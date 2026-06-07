package com.sheng.heritagenexus.service;

import com.sheng.heritagenexus.dto.AdminDTO;
import com.sheng.heritagenexus.entity.Account;
import com.sheng.heritagenexus.entity.Admin;
import com.sheng.heritagenexus.vo.AdminVO;
import com.sheng.heritagenexus.vo.PageVO;

import java.util.List;

public interface AdminService {

    void add(AdminDTO adminDTO);

    PageVO<AdminVO> selectPage(AdminDTO adminDTO, Integer pageNum, Integer pageSize);

    void updateById(AdminDTO adminDTO);

    void deleteById(Integer id);

    void deleteBatch(List<Integer> ids);

    Admin login(Account account);

    AdminVO selectById(Integer id);

    Admin selectEntityById(Integer id);

    List<AdminVO> selectAll(AdminDTO adminDTO);

    void updatePassWord(Account account);
}
