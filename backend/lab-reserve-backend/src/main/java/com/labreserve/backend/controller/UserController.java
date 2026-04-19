package com.labreserve.backend.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.labreserve.backend.common.annotation.RequireRole;
import com.labreserve.backend.common.result.Result;
import com.labreserve.backend.common.utils.JwtUtil;
import com.labreserve.backend.dto.LoginDTO;
import com.labreserve.backend.dto.UserQueryDTO;
import com.labreserve.backend.entity.User;
import com.labreserve.backend.service.UserService;
import com.labreserve.backend.vo.LoginVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody LoginDTO loginDTO) {
        User user = userService.login(loginDTO);
        
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        
        LoginVO loginVO = new LoginVO();
        loginVO.setToken(token);
        loginVO.setUserId(user.getId());
        loginVO.setUsername(user.getUsername());
        loginVO.setRealName(user.getRealName());
        loginVO.setRole(user.getRole());
        
        return Result.success(loginVO);
    }

    @GetMapping("/info")
    public Result<User> getUserInfo(@RequestHeader("Authorization") String authorization) {
        String token = authorization.replace("Bearer ", "");
        Long userId = jwtUtil.getUserIdFromToken(token);
        User user = userService.getUserById(userId);
        return Result.success(user);
    }

    @PostMapping("/register")
    public Result<User> register(@RequestBody User user) {
        User createdUser = userService.createUser(user);
        return Result.success(createdUser);
    }

    @PutMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<User> updateUser(@PathVariable Long id, @RequestBody User user) {
        User updatedUser = userService.updateUser(id, user);
        return Result.success(updatedUser);
    }

    @PutMapping("/{id}/password")
    public Result<Void> updatePassword(@PathVariable Long id, @RequestBody java.util.Map<String, String> request) {
        String oldPassword = request.get("oldPassword");
        String newPassword = request.get("newPassword");
        userService.updatePassword(id, oldPassword, newPassword);
        return Result.success();
    }

    @GetMapping("/list")
    @RequireRole("ADMIN")
    public Result<IPage<User>> getUserList(UserQueryDTO queryDTO) {
        IPage<User> page = userService.getUserList(queryDTO);
        return Result.success(page);
    }

    @DeleteMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success();
    }
}
