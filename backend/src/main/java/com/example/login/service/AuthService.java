package com.example.login.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.login.dto.LoginRequest;
import com.example.login.dto.LoginResponse;
import com.example.login.entity.LoginLog;
import com.example.login.entity.User;
import com.example.login.mapper.UserMapper;
import com.example.login.util.IpUtil;
import com.example.login.util.JwtUtil;
import com.example.login.util.SM2Util;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;

/**
 * 认证服务
 */
@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private LoginLogService loginLogService;

    @Value("${sm.sm2-private-key}")
    private String sm2PrivateKey;

    /**
     * 用户登录
     */
    public LoginResponse login(LoginRequest request, HttpServletRequest httpRequest) {
        String ipAddress = IpUtil.getClientIp(httpRequest);
        String deviceInfo = IpUtil.getDeviceInfo(httpRequest);
        String username = request.getUsername();

        // 1. 解密密码(SM2解密)
        String decryptedPassword;
        try {
            decryptedPassword = SM2Util.decrypt(request.getPassword(), sm2PrivateKey);
            logger.debug("密码解密成功");
        } catch (Exception e) {
            logger.error("密码解密失败", e);
            saveLoginLog(null, username, ipAddress, deviceInfo, 0, "密码解密失败");
            throw new RuntimeException("密码解密失败");
        }

        // 2. 查询用户
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, username);
        User user = userMapper.selectOne(queryWrapper);

        if (user == null) {
            logger.warn("用户不存在: {}", username);
            saveLoginLog(null, username, ipAddress, deviceInfo, 0, "用户不存在");
            throw new RuntimeException("用户名或密码错误");
        }

        // 3. 验证密码
        if (!passwordEncoder.matches(decryptedPassword, user.getPassword())) {
            logger.warn("密码错误: {}", username);
            saveLoginLog(user.getId(), username, ipAddress, deviceInfo, 0, "密码错误");
            throw new RuntimeException("用户名或密码错误");
        }

        // 4. 检查用户状态
        if (user.getStatus() == 0) {
            logger.warn("用户已禁用: {}", username);
            saveLoginLog(user.getId(), username, ipAddress, deviceInfo, 0, "用户已被禁用");
            throw new RuntimeException("用户已被禁用");
        }

        // 5. 生成JWT Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());

        // 6. 记录登录成功日志
        saveLoginLog(user.getId(), username, ipAddress, deviceInfo, 1, null);

        // 7. 构建响应
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setRealName(user.getRealName());
        response.setEmail(user.getEmail());

        logger.info("用户登录成功: {}", username);
        return response;
    }

    private void saveLoginLog(Long userId, String username, String ipAddress, String deviceInfo, int status, String failReason) {
        try {
            LoginLog loginLog = new LoginLog();
            loginLog.setUserId(userId);
            loginLog.setUsername(username);
            loginLog.setIpAddress(ipAddress);
            loginLog.setDeviceInfo(deviceInfo);
            loginLog.setStatus(status);
            loginLog.setFailReason(failReason);
            loginLogService.saveLoginLog(loginLog);
        } catch (Exception e) {
            logger.error("保存登录日志失败", e);
        }
    }
}
