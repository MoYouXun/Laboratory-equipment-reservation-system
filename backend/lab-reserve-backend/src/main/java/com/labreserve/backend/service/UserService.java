package com.labreserve.backend.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.labreserve.backend.dto.LoginDTO;
import com.labreserve.backend.dto.UserQueryDTO;
import com.labreserve.backend.entity.User;

public interface UserService {
    
    User login(LoginDTO loginDTO);
    
    User getUserById(Long id);
    
    User getUserByUsername(String username);
    
    User createUser(User user);
    
    User updateUser(Long id, User user);
    
    boolean updatePassword(Long id, String oldPassword, String newPassword);
    
    IPage<User> getUserList(UserQueryDTO queryDTO);
    
    boolean deleteUser(Long id);
    
    long count();
}
