package com.example.login.util;

import com.wf.captcha.SpecCaptcha;
import com.wf.captcha.base.Captcha;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 验证码工具类
 */
public class CaptchaUtil {
    
    private static final Logger logger = LoggerFactory.getLogger(CaptchaUtil.class);
    
    /**
     * 生成验证码
     * @return 验证码对象
     */
    public static Captcha generateCaptcha() {
        try {
            // 创建验证码对象
            SpecCaptcha captcha = new SpecCaptcha(130, 48, 4);
            // 设置字体
            captcha.setFont(Captcha.FONT_1);
            // 设置类型: 数字和字母混合
            captcha.setCharType(Captcha.TYPE_DEFAULT);
            
            logger.debug("生成验证码成功: {}", captcha.text());
            return captcha;
        } catch (Exception e) {
            logger.error("生成验证码失败", e);
            throw new RuntimeException("生成验证码失败", e);
        }
    }
    
    /**
     * 验证验证码
     * @param userInput 用户输入
     * @param correctCode 正确的验证码
     * @return 是否匹配
     */
    public static boolean verify(String userInput, String correctCode) {
        if (userInput == null || correctCode == null) {
            return false;
        }
        // 忽略大小写比较
        boolean result = userInput.equalsIgnoreCase(correctCode);
        logger.debug("验证码校验: 用户输入={}, 正确答案={}, 结果={}", userInput, correctCode, result);
        return result;
    }
}
