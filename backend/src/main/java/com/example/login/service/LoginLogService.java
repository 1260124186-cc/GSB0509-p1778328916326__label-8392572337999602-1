package com.example.login.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.login.entity.LoginLog;
import com.example.login.mapper.LoginLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LoginLogService {

    @Autowired
    private LoginLogMapper loginLogMapper;

    public void save(LoginLog loginLog) {
        loginLogMapper.insert(loginLog);
    }

    public List<LoginLog> getRecentLogs(Long userId, int limit) {
        LambdaQueryWrapper<LoginLog> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(LoginLog::getUserId, userId)
                .orderByDesc(LoginLog::getLoginTime)
                .last("LIMIT " + limit);
        return loginLogMapper.selectList(queryWrapper);
    }
}
