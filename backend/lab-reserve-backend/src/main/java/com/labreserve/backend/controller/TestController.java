package com.labreserve.backend.controller;

import com.labreserve.backend.common.result.Result;
import com.labreserve.backend.common.utils.PasswordUtil;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/test")
public class TestController {

    @GetMapping("/hello")
    public Result<String> hello() {
        return Result.success("Hello, Lab Reserve System!");
    }

    @GetMapping("/info")
    public Result<Map<String, Object>> getInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("system", "Lab Reserve System");
        info.put("version", "1.0.0");
        info.put("time", LocalDateTime.now());
        info.put("status", "running");
        return Result.success(info);
    }

    @GetMapping("/encode-password")
    public Result<String> encodePassword(@RequestParam String password) {
        String encodedPassword = PasswordUtil.encode(password);
        return Result.success(encodedPassword);
    }

    @GetMapping("/verify-password")
    public Result<Boolean> verifyPassword(@RequestParam String rawPassword, @RequestParam String encodedPassword) {
        boolean matches = PasswordUtil.matches(rawPassword, encodedPassword);
        return Result.success(matches);
    }
}
