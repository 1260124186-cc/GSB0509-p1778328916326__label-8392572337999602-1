package com.example.login.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("login_logs")
public class LoginLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String username;

    private String ip;

    private String location;

    private String device;

    private String browser;

    private String os;

    private Integer status;

    private String message;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime loginTime;
}
