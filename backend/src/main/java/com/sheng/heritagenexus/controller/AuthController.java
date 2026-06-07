package com.sheng.heritagenexus.controller;

import cn.hutool.core.bean.BeanUtil;
import com.sheng.heritagenexus.common.Result;
import com.sheng.heritagenexus.common.enums.RoleEnum;
import com.sheng.heritagenexus.dto.LoginDTO;
import com.sheng.heritagenexus.dto.PasswordDTO;
import com.sheng.heritagenexus.dto.RegisterDTO;
import com.sheng.heritagenexus.dto.UserDTO;
import com.sheng.heritagenexus.entity.Account;
import com.sheng.heritagenexus.service.AdminService;
import com.sheng.heritagenexus.service.UserService;
import com.sheng.heritagenexus.vo.LoginVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Resource(name = "adminServiceImpl")
    private AdminService adminService;
    @Resource(name = "userServiceImpl")
    private UserService userService;

    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody @Valid LoginDTO loginDTO) {
        Account account = new Account();
        account.setUserName(loginDTO.getUserName());
        account.setPassWord(loginDTO.getPassWord());
        account.setRole(loginDTO.getRole());
        Account loginAccount = null;
        if (RoleEnum.ADMIN.name().equals(account.getRole())) {
            loginAccount = adminService.login(account);
        } else if (RoleEnum.USER.name().equals(account.getRole())) {
            loginAccount = userService.login(account);
        }
        if (loginAccount == null) {
            return Result.error("登录失败，角色不合法");
        }
        LoginVO loginVO = new LoginVO();
        BeanUtil.copyProperties(loginAccount, loginVO);
        return Result.success(loginVO);
    }

    @PostMapping("/register")
    public Result<Void> register(@RequestBody @Valid RegisterDTO registerDTO) {
        UserDTO userDTO = new UserDTO();
        BeanUtil.copyProperties(registerDTO, userDTO);
        userService.registerUser(userDTO);
        return Result.success();
    }

    @PutMapping("/updatePassWord")
    public Result<Void> updatePassWord(@RequestBody @Valid PasswordDTO passwordDTO) {
        Account account = new Account();
        BeanUtil.copyProperties(passwordDTO, account);
        if (RoleEnum.ADMIN.name().equals(account.getRole())) {
            adminService.updatePassWord(account);
        } else if (RoleEnum.USER.name().equals(account.getRole())) {
            userService.updatePassWord(account);
        }
        return Result.success();
    }
}
