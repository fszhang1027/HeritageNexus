package com.sheng.heritagenexus.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.sheng.heritagenexus.common.Constants;
import com.sheng.heritagenexus.common.enums.ResultCodeEnum;
import com.sheng.heritagenexus.common.enums.RoleEnum;
import com.sheng.heritagenexus.dto.AdminDTO;
import com.sheng.heritagenexus.entity.Account;
import com.sheng.heritagenexus.entity.Admin;
import com.sheng.heritagenexus.common.auth.JwtUtil;
import com.sheng.heritagenexus.common.exception.CustomException;
import com.sheng.heritagenexus.mapper.AdminMapper;
import com.sheng.heritagenexus.service.AdminService;
import com.sheng.heritagenexus.vo.AdminVO;
import com.sheng.heritagenexus.vo.PageVO;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminServiceImpl implements AdminService {

    @Resource
    private AdminMapper adminMapper;
    @Resource
    private PasswordEncoder passwordEncoder;
    @Resource
    private JwtUtil jwtUtil;

    @Override
    public void add(AdminDTO dto) {
        Admin admin = new Admin();
        BeanUtil.copyProperties(dto, admin);
        Admin dbAdmin = adminMapper.selectByUserName(admin.getUserName());
        if (ObjectUtil.isNotEmpty(dbAdmin)) {
            throw new CustomException(ResultCodeEnum.USER_EXIST_ERROR);
        }
        if (ObjectUtil.isEmpty(admin.getPassWord())) {
            admin.setPassWord(Constants.USER_DEFAULT_PASSWORD);
        }
        String encryptedPassword = passwordEncoder.encode(admin.getPassWord());
        admin.setPassWord(encryptedPassword);
        if (ObjectUtil.isEmpty(admin.getName())) {
            admin.setName(admin.getUserName());
        }
        admin.setRole(RoleEnum.ADMIN.name());
        adminMapper.insert(admin);
    }

    @Override
    public List<AdminVO> selectAll(AdminDTO dto) {
        Admin admin = new Admin();
        BeanUtil.copyProperties(dto, admin);
        List<Admin> list = adminMapper.selectAll(admin);
        return list.stream().map(a -> {
            AdminVO vo = new AdminVO();
            BeanUtil.copyProperties(a, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public AdminVO selectById(Integer id) {
        Admin admin = adminMapper.selectById(id);
        if (admin == null) {
            return null;
        }
        AdminVO vo = new AdminVO();
        BeanUtil.copyProperties(admin, vo);
        return vo;
    }

    @Override
    public PageVO<AdminVO> selectPage(AdminDTO dto, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        Admin admin = new Admin();
        BeanUtil.copyProperties(dto, admin);
        List<Admin> list = adminMapper.selectAll(admin);
        PageInfo<Admin> pageInfo = PageInfo.of(list);
        List<AdminVO> voList = pageInfo.getList().stream().map(a -> {
            AdminVO vo = new AdminVO();
            BeanUtil.copyProperties(a, vo);
            return vo;
        }).collect(Collectors.toList());
        PageInfo<AdminVO> voPageInfo = new PageInfo<>();
        voPageInfo.setList(voList);
        voPageInfo.setTotal(pageInfo.getTotal());
        voPageInfo.setPageNum(pageInfo.getPageNum());
        voPageInfo.setPageSize(pageInfo.getPageSize());
        voPageInfo.setPages(pageInfo.getPages());
        return PageVO.from(voPageInfo);
    }

    @Override
    public void updateById(AdminDTO dto) {
        Admin admin = new Admin();
        BeanUtil.copyProperties(dto, admin);
        adminMapper.updateById(admin);
    }

    @Override
    public void deleteById(Integer id) {
        adminMapper.deleteById(id);
    }

    @Override
    public void deleteBatch(List<Integer> ids) {
        adminMapper.deleteBatchByIds(ids);
    }

    @Override
    public Admin selectEntityById(Integer id) {
        return adminMapper.selectById(id);
    }

    @Override
    public Admin login(Account account) {
        Admin dbAdmin = adminMapper.selectByUserName(account.getUserName());
        if (ObjectUtil.isNull(dbAdmin)) {
            throw new CustomException(ResultCodeEnum.USER_NOT_EXIST_ERROR);
        }
        String dbPassword = dbAdmin.getPassWord();
        boolean passwordMatch = false;
        if (dbPassword.startsWith("$2a$") && dbPassword.length() >= 60) {
            passwordMatch = passwordEncoder.matches(account.getPassWord(), dbPassword);
        } else {
            passwordMatch = dbPassword.equals(account.getPassWord());
            if (passwordMatch) {
                String encryptedPassword = passwordEncoder.encode(account.getPassWord());
                dbAdmin.setPassWord(encryptedPassword);
                adminMapper.updateById(dbAdmin);
            }
        }
        if (!passwordMatch) {
            throw new CustomException(ResultCodeEnum.USER_ACCOUNT_ERROR);
        }
        String token = jwtUtil.generateToken(dbAdmin.getId().longValue(), dbAdmin.getName(), dbAdmin.getRole());
        dbAdmin.setToken(token);
        return dbAdmin;
    }

    @Override
    public void updatePassWord(Account account) {
        Admin dbAdmin = adminMapper.selectByUserName(account.getUserName());
        if (ObjectUtil.isNull(dbAdmin)) {
            throw new CustomException(ResultCodeEnum.USER_NOT_EXIST_ERROR);
        }
        if (!passwordEncoder.matches(account.getPassWord(), dbAdmin.getPassWord())) {
            throw new CustomException(ResultCodeEnum.PARAM_PASSWORD_ERROR);
        }
        String bcPassword = passwordEncoder.encode(account.getNewPassWord());
        dbAdmin.setPassWord(bcPassword);
        adminMapper.updateById(dbAdmin);
    }

}
