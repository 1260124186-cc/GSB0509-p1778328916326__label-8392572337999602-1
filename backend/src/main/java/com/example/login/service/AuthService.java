package com.example.login.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.login.dto.LoginRequest;
import com.example.login.dto.LoginResponse;
import com.example.login.entity.User;
import com.example.login.mapper.UserMapper;
import com.example.login.util.JwtUtil;
import com.example.login.util.SM2Util;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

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
    public LoginResponse login(LoginRequest request, String ipAddress, String deviceInfo) {
        // 1. 解密密码(SM2解密)
        String decryptedPassword;
        try {
            decryptedPassword = SM2Util.decrypt(request.getPassword(), sm2PrivateKey);
            logger.debug("密码解密成功");
        } catch (Exception e) {
            logger.error("密码解密失败", e);
            throw new RuntimeException("密码解密失败");
        }

        // 2. 查询用户
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, request.getUsername());
        User user = userMapper.selectOne(queryWrapper);

        if (user == null) {
            logger.warn("用户不存在: {}", request.getUsername());
            throw new RuntimeException("用户名或密码错误");
        }

        // 3. 验证密码
        if (!passwordEncoder.matches(decryptedPassword, user.getPassword())) {
            logger.warn("密码错误: {}", request.getUsername());
            throw new RuntimeException("用户名或密码错误");
        }

        // 4. 检查用户状态
        if (user.getStatus() == 0) {
            logger.warn("用户已禁用: {}", request.getUsername());
            throw new RuntimeException("用户已被禁用");
        }

        // 5. 生成JWT Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());

        // 6. 记录登录日志
        loginLogService.saveLoginLog(user.getId(), user.getUsername(), ipAddress, deviceInfo);

        // 7. 构建响应
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setRealName(user.getRealName());
        response.setEmail(user.getEmail());

        logger.info("用户登录成功: {}", request.getUsername());
        return response;
    }
}
