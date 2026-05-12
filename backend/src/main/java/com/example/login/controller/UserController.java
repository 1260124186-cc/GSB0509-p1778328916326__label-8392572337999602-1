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
    private LoginLogService loginLogService;

    @Autowired
    private JwtUtil jwtUtil;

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

    /**
     * 获取当前用户最近的登录日志
     */
    @GetMapping("/login-logs")
    public Result<List<LoginLog>> getLoginLogs(@RequestHeader("Authorization") String token,
                                               @RequestParam(defaultValue = "10") int limit) {
        try {
            // 从Token中获取用户ID
            Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
            if (userId == null) {
                return Result.error(401, "Token无效");
            }

            // 查询最近登录日志
            List<LoginLog> logs = loginLogService.getRecentLoginLogs(userId, limit);

            return Result.success(logs);

        } catch (Exception e) {
            logger.error("获取登录日志失败", e);
            return Result.error("获取登录日志失败");
        }
    }
}
