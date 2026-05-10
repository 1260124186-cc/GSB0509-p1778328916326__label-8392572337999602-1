package com.example.login.controller;

import com.alibaba.fastjson2.JSON;
import com.example.login.common.Result;
import com.example.login.dto.CaptchaResponse;
import com.example.login.dto.LoginRequest;
import com.example.login.dto.LoginResponse;
import com.example.login.service.AuthService;
import com.example.login.util.CaptchaUtil;
import com.example.login.util.SM4Util;
import com.wf.captcha.base.Captcha;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import java.util.UUID;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
    private static final String CAPTCHA_SESSION_PREFIX = "CAPTCHA_";

    @Autowired
    private AuthService authService;

    @Value("${sm.sm4-key}")
    private String sm4Key;

    /**
     * 获取验证码
     */
    @GetMapping("/captcha")
    public Result<CaptchaResponse> getCaptcha(HttpSession session) {
        try {
            // 生成验证码
            Captcha captcha = CaptchaUtil.generateCaptcha();

            // 生成验证码Key
            String captchaKey = UUID.randomUUID().toString();

            // 将验证码存入Session
            session.setAttribute(CAPTCHA_SESSION_PREFIX + captchaKey, captcha.text());

            // 构建响应
            CaptchaResponse response = new CaptchaResponse();
            response.setCaptchaKey(captchaKey);
            response.setCaptchaImage(captcha.toBase64());

            logger.debug("生成验证码成功, key: {}", captchaKey);
            return Result.success(response);

        } catch (Exception e) {
            logger.error("生成验证码失败", e);
            return Result.error("生成验证码失败");
        }
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request, HttpSession session, HttpServletRequest httpRequest) {
        try {
            // 1. 验证验证码
            String sessionCaptcha = (String) session.getAttribute(CAPTCHA_SESSION_PREFIX + request.getCaptchaKey());
            if (sessionCaptcha == null) {
                logger.warn("验证码已过期");
                return Result.error(400, "验证码已过期,请刷新");
            }

            if (!CaptchaUtil.verify(request.getCaptcha(), sessionCaptcha)) {
                logger.warn("验证码错误: 用户输入={}, 正确答案={}", request.getCaptcha(), sessionCaptcha);
                return Result.error(400, "验证码错误");
            }

            // 验证成功后删除Session中的验证码
            session.removeAttribute(CAPTCHA_SESSION_PREFIX + request.getCaptchaKey());

            // 获取IP地址和设备信息
            String ipAddress = getClientIp(httpRequest);
            String deviceInfo = httpRequest.getHeader("User-Agent");

            // 2. 执行登录
            LoginResponse loginResponse = authService.login(request, ipAddress, deviceInfo);

            // 3. 直接返回响应数据(暂不使用SM4加密,避免兼容性问题)
            logger.info("用户登录成功: {}", request.getUsername());
            return Result.success("登录成功", loginResponse);

        } catch (RuntimeException e) {
            logger.error("登录失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        } catch (Exception e) {
            logger.error("登录异常", e);
            return Result.error("登录失败,请稍后重试");
        }
    }

    /**
     * 退出登录
     */
    @PostMapping("/logout")
    public Result<?> logout(HttpSession session) {
        session.invalidate();
        logger.info("用户退出登录");
        return Result.success("退出成功");
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
