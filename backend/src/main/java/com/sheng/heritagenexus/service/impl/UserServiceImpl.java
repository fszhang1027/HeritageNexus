package com.sheng.heritagenexus.service.impl;

import com.sheng.heritagenexus.common.cache.SharedCache;

import com.sheng.heritagenexus.common.auth.SecurityContext;

import com.sheng.heritagenexus.converter.AccountConverter;
import cn.hutool.core.util.ObjectUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.sheng.heritagenexus.common.Constants;
import com.sheng.heritagenexus.common.enums.ResultCodeEnum;
import com.sheng.heritagenexus.common.enums.RoleEnum;
import com.sheng.heritagenexus.dto.UserDTO;
import com.sheng.heritagenexus.entity.Account;
import com.sheng.heritagenexus.entity.User;
import com.sheng.heritagenexus.common.auth.JwtUtil;
import com.sheng.heritagenexus.common.exception.CustomException;
import com.sheng.heritagenexus.mapper.UserMapper;
import com.sheng.heritagenexus.service.UserService;
import com.sheng.heritagenexus.vo.PageVO;
import com.sheng.heritagenexus.vo.UserVO;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    @Resource
    private AccountConverter converter;

    @Resource
    private SharedCache cache;

    @Resource
    private UserMapper userMapper;
    @Resource
    private PasswordEncoder passwordEncoder;
    @Resource
    private JwtUtil jwtUtil;

    @Override
    public void registerUser(UserDTO dto) {
        User user = converter.toEntity(dto);

        User dbUser = userMapper.selectByUserName(user.getUserName());
        if (ObjectUtil.isNotEmpty(dbUser)) {
            throw new CustomException(ResultCodeEnum.USER_EXIST_ERROR);
        }
        if (ObjectUtil.isEmpty(user.getPassWord())) {
            user.setPassWord(Constants.USER_DEFAULT_PASSWORD);
        }
        String encryptedPassword = passwordEncoder.encode(user.getPassWord());
        user.setPassWord(encryptedPassword);
        if (ObjectUtil.isEmpty(user.getName())) {
            user.setName(user.getUserName());
        }
        user.setRole(RoleEnum.USER.name());
        userMapper.insert(user);
        cache.evict(SharedCache.COUNTS);
    }

    @Override
    public UserVO selectById(Integer id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            return null;
        }
        return converter.toView(user);
    }

    @Override
    public User selectEntityById(Integer id) {
        return userMapper.selectById(id);
    }

    @Override
    public List<UserVO> selectAll(UserDTO dto) {
        User user = converter.toEntity(dto);
        List<User> userList = userMapper.selectAll(user);
        return userList.stream().map(converter::toView).toList();
    }

    @Override
    public PageVO<UserVO> selectPage(UserDTO dto, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        User user = converter.toEntity(dto);
        List<User> userList = userMapper.selectAll(user);
        PageInfo<User> pageInfo = PageInfo.of(userList);
        return PageVO.convert(pageInfo, converter::toView);
    }

    @Override
    public void updateById(UserDTO dto) {
        SecurityContext.checkOwner(dto.getId());
        User user = converter.toProfile(dto);
        userMapper.updateById(user);
    }

    @Override
    public void deleteById(Integer id) {
        userMapper.deleteById(id);
        cache.evict(SharedCache.COUNTS);
    }

    @Override
    public void deleteBatch(List<Integer> ids) {
        userMapper.deleteBatchByIds(ids);
        cache.evict(SharedCache.COUNTS);
    }

    @Override
    public User login(Account account) {
        User dbUser = userMapper.selectByUserName(account.getUserName());
        if (ObjectUtil.isNull(dbUser)) {
            throw new CustomException(ResultCodeEnum.USER_LOGIN_ERROR);
        }
        String dbPassword = dbUser.getPassWord();
        boolean passwordMatch = false;
        if (dbPassword.startsWith("$2a$") && dbPassword.length() >= 60) {
            passwordMatch = passwordEncoder.matches(account.getPassWord(), dbPassword);
        } else {
            passwordMatch = dbPassword.equals(account.getPassWord());
            if (passwordMatch) {
                String encryptedPassword = passwordEncoder.encode(account.getPassWord());
                dbUser.setPassWord(encryptedPassword);
                userMapper.updateById(dbUser);
            }
        }
        if (!passwordMatch) {
            throw new CustomException(ResultCodeEnum.USER_LOGIN_ERROR);
        }
        String token = jwtUtil.generateToken(dbUser.getId().longValue(), dbUser.getUserName(), dbUser.getRole());
        dbUser.setToken(token);
        return dbUser;
    }

    @Override
    public void updatePassWord(Account account) {
        User dbUser = userMapper.selectById(account.getId());
        if (ObjectUtil.isNull(dbUser)) {
            throw new CustomException(ResultCodeEnum.USER_NOT_EXIST_ERROR);
        }
        if (!passwordEncoder.matches(account.getPassWord(), dbUser.getPassWord())) {
            throw new CustomException(ResultCodeEnum.PARAM_PASSWORD_ERROR);
        }
        String bcPassword = passwordEncoder.encode(account.getNewPassWord());
        dbUser.setPassWord(bcPassword);
        userMapper.updateById(dbUser);
    }

    @Override
    public long selectCount() {
        return userMapper.selectCount();
    }
}
