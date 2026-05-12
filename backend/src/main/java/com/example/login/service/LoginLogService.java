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

import java.util.List;

@Service
public class LoginLogService {

    private static final Logger logger = LoggerFactory.getLogger(LoginLogService.class);

    @Autowired
    private LoginLogMapper loginLogMapper;

    public void saveLoginLog(LoginLog loginLog) {
        try {
            loginLogMapper.insert(loginLog);
            logger.debug("登录日志保存成功: userId={}", loginLog.getUserId());
        } catch (Exception e) {
            logger.error("登录日志保存失败", e);
        }
    }

    public List<LoginLog> getRecentLoginLogs(Long userId, int limit) {
        LambdaQueryWrapper<LoginLog> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(LoginLog::getUserId, userId)
                .eq(LoginLog::getStatus, 1)
                .orderByDesc(LoginLog::getLoginTime)
                .last("LIMIT " + limit);
        return loginLogMapper.selectList(queryWrapper);
    }

    public IPage<LoginLog> getLoginLogsByPage(Long userId, int pageNum, int pageSize) {
        LambdaQueryWrapper<LoginLog> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(LoginLog::getUserId, userId)
                .orderByDesc(LoginLog::getLoginTime);
        Page<LoginLog> page = new Page<>(pageNum, pageSize);
        return loginLogMapper.selectPage(page, queryWrapper);
    }
}
