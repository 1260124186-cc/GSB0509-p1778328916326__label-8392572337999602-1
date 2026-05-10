package com.example.login.util;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.util.HexUtil;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.Security;

/**
 * SM4加密工具类
 * 国密SM4对称加密算法
 */
public class SM4Util {
    
    private static final Logger logger = LoggerFactory.getLogger(SM4Util.class);
    private static final String ALGORITHM = "SM4/ECB/PKCS5Padding";
    
    static {
        // 添加BouncyCastle Provider
        if (Security.getProvider(BouncyCastleProvider.PROVIDER_NAME) == null) {
            Security.addProvider(new BouncyCastleProvider());
        }
    }
    
    /**
     * 生成SM4密钥
     */
    public static String generateKey() throws Exception {
        KeyGenerator keyGenerator = KeyGenerator.getInstance("SM4", BouncyCastleProvider.PROVIDER_NAME);
        keyGenerator.init(128);
        SecretKey secretKey = keyGenerator.generateKey();
        return HexUtil.encodeHexStr(secretKey.getEncoded());
    }
    
    /**
     * SM4加密
     * @param plainText 明文
     * @param keyHex 密钥(16进制字符串)
     * @return 密文(Base64编码)
     */
    public static String encrypt(String plainText, String keyHex) {
        try {
            byte[] keyBytes = HexUtil.decodeHex(keyHex);
            SecretKeySpec keySpec = new SecretKeySpec(keyBytes, "SM4");
            
            Cipher cipher = Cipher.getInstance(ALGORITHM, BouncyCastleProvider.PROVIDER_NAME);
            cipher.init(Cipher.ENCRYPT_MODE, keySpec);
            
            byte[] encrypted = cipher.doFinal(plainText.getBytes("UTF-8"));
            String result = Base64.encode(encrypted);
            logger.debug("SM4加密成功");
            return result;
            
        } catch (Exception e) {
            logger.error("SM4加密失败", e);
            throw new RuntimeException("SM4加密失败: " + e.getMessage());
        }
    }
    
    /**
     * SM4解密
     * @param cipherText 密文(Base64编码)
     * @param keyHex 密钥(16进制字符串)
     * @return 明文
     */
    public static String decrypt(String cipherText, String keyHex) {
        try {
            byte[] keyBytes = HexUtil.decodeHex(keyHex);
            SecretKeySpec keySpec = new SecretKeySpec(keyBytes, "SM4");
            
            Cipher cipher = Cipher.getInstance(ALGORITHM, BouncyCastleProvider.PROVIDER_NAME);
            cipher.init(Cipher.DECRYPT_MODE, keySpec);
            
            byte[] cipherData = Base64.decode(cipherText);
            byte[] decrypted = cipher.doFinal(cipherData);
            String result = new String(decrypted, "UTF-8");
            logger.debug("SM4解密成功");
            return result;
            
        } catch (Exception e) {
            logger.error("SM4解密失败", e);
            throw new RuntimeException("SM4解密失败: " + e.getMessage());
        }
    }
}
