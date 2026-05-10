package com.example.login.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.login.entity.LoginLog;
import com.example.login.mapper.LoginLogMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class LoginLogService {

    private static final Logger logger = LoggerFactory.getLogger(LoginLogService.class);

    @Autowired
    private LoginLogMapper loginLogMapper;

    public void saveLoginLog(Long userId, String username, String ipAddress, String deviceInfo) {
        try {
            LoginLog log = new LoginLog();
            log.setUserId(userId);
            log.setUsername(username);
            log.setIpAddress(ipAddress);
            log.setDeviceInfo(deviceInfo);
            log.setLoginTime(LocalDateTime.now());
            loginLogMapper.insert(log);
            logger.debug("登录日志记录成功: userId={}, username={}", userId, username);
        } catch (Exception e) {
            logger.error("记录登录日志失败", e);
        }
    }

    public List<LoginLog> getRecentLoginLogs(Long userId, int limit) {
        try {
            LambdaQueryWrapper<LoginLog> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(LoginLog::getUserId, userId)
                    .orderByDesc(LoginLog::getLoginTime);

            Page<LoginLog> page = new Page<>(1, limit);
            IPage<LoginLog> result = loginLogMapper.selectPage(page, queryWrapper);
            return result.getRecords();
        } catch (Exception e) {
            logger.error("查询登录日志失败", e);
            return null;
        }
    }
}
