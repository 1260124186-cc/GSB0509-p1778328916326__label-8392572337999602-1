package com.example.login.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 验证码响应DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CaptchaResponse {
    
    /**
     * 验证码Key
     */
    private String captchaKey;
    
    /**
     * 验证码图片(Base64编码)
     */
    private String captchaImage;
}
