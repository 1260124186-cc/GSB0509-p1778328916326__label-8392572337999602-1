package com.example.login.controller;

import com.alibaba.fastjson2.JSON;
import com.example.login.common.Result;
import com.example.login.dto.CaptchaResponse;
import com.example.login.dto.LoginRequest;
import com.example.login.dto.LoginResponse;
import com.example.login.entity.LoginLog;
import com.example.login.service.AuthService;
import com.example.login.service.LoginLogService;
import com.example.login.util.CaptchaUtil;
import com.example.login.util.DeviceUtil;
import com.example.login.util.IpUtil;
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
import java.time.LocalDateTime;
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

    @Autowired
    private LoginLogService loginLogService;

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
            String sessionCaptcha = (String) session.getAttribute(CAPTCHA_SESSION_PREFIX + request.getCaptchaKey());
            if (sessionCaptcha == null) {
                logger.warn("验证码已过期");
                return Result.error(400, "验证码已过期,请刷新");
            }

            if (!CaptchaUtil.verify(request.getCaptcha(), sessionCaptcha)) {
                logger.warn("验证码错误: 用户输入={}, 正确答案={}", request.getCaptcha(), sessionCaptcha);
                return Result.error(400, "验证码错误");
            }

            session.removeAttribute(CAPTCHA_SESSION_PREFIX + request.getCaptchaKey());

            LoginResponse loginResponse = authService.login(request);

            LoginLog loginLog = new LoginLog();
            loginLog.setUserId(loginResponse.getUserId());
            loginLog.setUsername(request.getUsername());
            loginLog.setIp(IpUtil.getIpAddress(httpRequest));
            loginLog.setDevice(DeviceUtil.getDevice(httpRequest));
            loginLog.setBrowser(DeviceUtil.getBrowser(httpRequest));
            loginLog.setOs(DeviceUtil.getOs(httpRequest));
            loginLog.setStatus(1);
            loginLog.setMessage("登录成功");
            loginLog.setLoginTime(LocalDateTime.now());
            loginLogService.save(loginLog);

            logger.info("用户登录成功: {}", request.getUsername());
            return Result.success("登录成功", loginResponse);

        } catch (RuntimeException e) {
            logger.error("登录失败: {}", e.getMessage());

            LoginLog failLog = new LoginLog();
            failLog.setUsername(request.getUsername());
            failLog.setIp(IpUtil.getIpAddress(httpRequest));
            failLog.setDevice(DeviceUtil.getDevice(httpRequest));
            failLog.setBrowser(DeviceUtil.getBrowser(httpRequest));
            failLog.setOs(DeviceUtil.getOs(httpRequest));
            failLog.setStatus(0);
            failLog.setMessage(e.getMessage());
            failLog.setLoginTime(LocalDateTime.now());
            loginLogService.save(failLog);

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
}
