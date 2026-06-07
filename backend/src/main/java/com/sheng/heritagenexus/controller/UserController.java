package com.sheng.heritagenexus.controller;

import com.sheng.heritagenexus.common.Result;
import com.sheng.heritagenexus.dto.UserDTO;
import com.sheng.heritagenexus.service.UserService;
import com.sheng.heritagenexus.vo.PageVO;
import com.sheng.heritagenexus.vo.UserVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {

    @Resource(name = "userServiceImpl")
    private UserService userService;

    @PostMapping("/add")
    public Result<Void> add(@RequestBody @Valid UserDTO userDTO) {
        userService.registerUser(userDTO);
        return Result.success();
    }

    @GetMapping("/selectById/{id}")
    public Result<UserVO> selectById(@PathVariable Integer id) {
        return Result.success(userService.selectById(id));
    }

    @GetMapping("/selectAll")
    public Result<List<UserVO>> selectAll(UserDTO userDTO) {
        return Result.success(userService.selectAll(userDTO));
    }

    @GetMapping("/selectPage")
    public Result<PageVO<UserVO>> selectPage(UserDTO userDTO,
                                              @RequestParam(defaultValue = "1") Integer pageNum,
                                              @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(userService.selectPage(userDTO, pageNum, pageSize));
    }

    @PutMapping("/update")
    public Result<Void> update(@RequestBody @Valid UserDTO userDTO) {
        userService.updateById(userDTO);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        userService.deleteById(id);
        return Result.success();
    }

    @DeleteMapping("/delete/batch")
    public Result<Void> deleteBatch(@RequestBody List<Integer> ids) {
        userService.deleteBatch(ids);
        return Result.success();
    }

}
