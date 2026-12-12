package com.sheng.heritagenexus.controller;

import com.sheng.heritagenexus.common.audit.OperationLog;

import com.sheng.heritagenexus.common.auth.SecurityContext;

import com.sheng.heritagenexus.converter.AccountConverter;
import com.sheng.heritagenexus.common.Result;
import com.sheng.heritagenexus.common.enums.RoleEnum;
import com.sheng.heritagenexus.dto.LoginDTO;
import com.sheng.heritagenexus.dto.PasswordDTO;
import com.sheng.heritagenexus.dto.RegisterDTO;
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

    @Resource
    private AccountConverter converter;
    @Resource(name = "adminServiceImpl")
    private AdminService adminService;
    @Resource(name = "userServiceImpl")
    private UserService userService;

    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody @Valid LoginDTO loginDTO) {
        Account account = converter.toAccount(loginDTO);
        if (RoleEnum.ADMIN.name().equals(account.getRole())) {
            return Result.success(converter.toLogin(adminService.login(account)));
        }
        if (RoleEnum.USER.name().equals(account.getRole())) {
            return Result.success(converter.toLogin(userService.login(account)));
        }
        return Result.error("登录失败，角色不合法");
    }

    @PostMapping("/register")
    public Result<Void> register(@RequestBody @Valid RegisterDTO registerDTO) {
        userService.registerUser(converter.toRegistration(registerDTO));
        return Result.success();
    }

    @OperationLog(module = "账号管理", action = "修改密码")
    @PutMapping("/updatePassWord")
    public Result<Void> updatePassWord(@RequestBody @Valid PasswordDTO passwordDTO) {
        Account account = converter.toAccount(passwordDTO);
        account.setId(SecurityContext.userId());
        account.setRole(SecurityContext.getCurrentUser().getRole());
        if (RoleEnum.ADMIN.name().equals(account.getRole())) {
            adminService.updatePassWord(account);
        } else if (RoleEnum.USER.name().equals(account.getRole())) {
            userService.updatePassWord(account);
        }
        return Result.success();
    }
}
