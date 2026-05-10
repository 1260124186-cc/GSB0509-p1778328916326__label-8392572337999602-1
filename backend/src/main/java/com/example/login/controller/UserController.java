package com.example.login.controller;

import com.example.login.common.Result;
import com.example.login.entity.LoginLog;
import com.example.login.entity.User;
import com.example.login.service.LoginLogService;
import com.example.login.service.UserService;
import com.example.login.util.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/api/user")
public class UserController {
    
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private LoginLogService loginLogService;
    
    /**
     * 获取当前用户信息
     */
    @GetMapping("/info")
    public Result<User> getUserInfo(@RequestHeader("Authorization") String token) {
        try {
            // 从Token中获取用户ID
            Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            if (userId == null) {
                return Result.error(401, "Token无效");
            }
            
            // 查询用户信息
            User user = userService.getUserById(userId);
            if (user == null) {
                return Result.error(404, "用户不存在");
            }
            
            // 清除密码字段
            user.setPassword(null);
            
            return Result.success(user);
            
        } catch (Exception e) {
            logger.error("获取用户信息失败", e);
            return Result.error("获取用户信息失败");
        }
    }
    
    @GetMapping("/login-logs")
    public Result<List<LoginLog>> getRecentLoginLogs(@RequestHeader("Authorization") String token) {
        try {
            Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            if (userId == null) {
                return Result.error(401, "Token无效");
            }
            
            List<LoginLog> logs = loginLogService.getRecentLoginLogs(userId, 10);
            return Result.success(logs);
            
        } catch (Exception e) {
            logger.error("获取登录日志失败", e);
            return Result.error("获取登录日志失败");
        }
    }
}
