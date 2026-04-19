package com.labreserve.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.labreserve.backend.common.exception.BusinessException;
import com.labreserve.backend.common.utils.JwtUtil;
import com.labreserve.backend.common.utils.PasswordUtil;
import com.labreserve.backend.dto.LoginDTO;
import com.labreserve.backend.dto.UserQueryDTO;
import com.labreserve.backend.entity.User;
import com.labreserve.backend.mapper.UserMapper;
import com.labreserve.backend.service.UserService;
import com.labreserve.backend.vo.LoginVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public User login(LoginDTO loginDTO) {
        if (loginDTO.getUsername() == null || loginDTO.getUsername().isEmpty()) {
            throw new BusinessException(400, "用户名不能为空");
        }
        if (loginDTO.getPassword() == null || loginDTO.getPassword().isEmpty()) {
            throw new BusinessException(400, "密码不能为空");
        }

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, loginDTO.getUsername());
        User user = this.getOne(wrapper);

        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }

        if (!PasswordUtil.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new BusinessException(401, "密码错误");
        }

        return user;
    }

    @Override
    public User getUserById(Long id) {
        return super.getById(id);
    }

    @Override
    public User getUserByUsername(String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        return this.getOne(wrapper);
    }

    @Override
    public User createUser(User user) {
        if (user.getUsername() == null || user.getUsername().isEmpty()) {
            throw new BusinessException(400, "用户名不能为空");
        }
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            throw new BusinessException(400, "密码不能为空");
        }
        if (user.getRealName() == null || user.getRealName().isEmpty()) {
            throw new BusinessException(400, "真实姓名不能为空");
        }
        if (user.getRole() == null || user.getRole().isEmpty()) {
            throw new BusinessException(400, "角色不能为空");
        }

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, user.getUsername());
        if (this.getOne(wrapper) != null) {
            throw new BusinessException(400, "用户名已存在");
        }

        user.setPassword(PasswordUtil.encode(user.getPassword()));
        this.save(user);
        return user;
    }

    @Override
    public User updateUser(Long id, User user) {
        User existingUser = super.getById(id);
        if (existingUser == null) {
            throw new BusinessException(404, "用户不存在");
        }

        if (user.getRealName() != null && !user.getRealName().isEmpty()) {
            existingUser.setRealName(user.getRealName());
        }

        if (user.getEmail() != null && !user.getEmail().isEmpty()) {
            existingUser.setEmail(user.getEmail());
        }

        if (user.getPhone() != null && !user.getPhone().isEmpty()) {
            existingUser.setPhone(user.getPhone());
        }

        if (user.getRole() != null && !user.getRole().isEmpty()) {
            existingUser.setRole(user.getRole());
        }

        this.updateById(existingUser);
        return existingUser;
    }

    @Override
    public boolean updatePassword(Long id, String oldPassword, String newPassword) {
        User user = super.getById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }

        if (!PasswordUtil.matches(oldPassword, user.getPassword())) {
            throw new BusinessException(400, "旧密码错误");
        }

        if (newPassword == null || newPassword.isEmpty()) {
            throw new BusinessException(400, "新密码不能为空");
        }

        user.setPassword(PasswordUtil.encode(newPassword));
        return this.updateById(user);
    }

    @Override
    public IPage<User> getUserList(UserQueryDTO queryDTO) {
        Page<User> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(queryDTO.getUsername() != null && !queryDTO.getUsername().isEmpty(), User::getUsername, queryDTO.getUsername())
               .like(queryDTO.getRealName() != null && !queryDTO.getRealName().isEmpty(), User::getRealName, queryDTO.getRealName())
               .eq(queryDTO.getRole() != null && !queryDTO.getRole().isEmpty(), User::getRole, queryDTO.getRole())
               .orderByDesc(User::getCreateTime);
        
        return this.page(page, wrapper);
    }

    @Override
    public boolean deleteUser(Long id) {
        User user = super.getById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        return this.removeById(id);
    }

    @Override
    public long count() {
        return super.count();
    }
}
