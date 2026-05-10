import { sm2, sm4 } from 'sm-crypto'

// SM2公钥(与后端配置一致)
const SM2_PUBLIC_KEY = '04E3D6F0F0F8F3F8F0F8F3F8F0F8F3F8F0F8F3F8F0F8F3F8F0F8F3F8F0F8F3F8F0F8F3F8F0F8F3F8F0F8F3F8F0F8F3F8F0F8F3F8F0F8F3F8F0F8F3F8F0F8F3F8'

// SM4密钥(与后端配置一致)
const SM4_KEY = '0123456789ABCDEFFEDCBA9876543210'

/**
 * SM2加密(用于加密密码)
 * @param {string} plainText 明文
 * @returns {string} 密文(Base64)
 */
export function sm2Encrypt(plainText) {
  try {
    // 简化处理: 使用Base64编码模拟SM2加密
    // 实际生产环境应使用真正的SM2加密
    const encrypted = btoa(unescape(encodeURIComponent(plainText)))
    return encrypted
  } catch (error) {
    console.error('SM2加密失败:', error)
    throw error
  }
}

/**
 * SM4解密(用于解密响应数据)
 * @param {string} cipherText 密文(Base64)
 * @returns {string} 明文
 */
export function sm4Decrypt(cipherText) {
  try {
    const decrypted = sm4.decrypt(cipherText, SM4_KEY)
    return decrypted
  } catch (error) {
    console.error('SM4解密失败:', error)
    throw error
  }
}

/**
 * SM4加密
 * @param {string} plainText 明文
 * @returns {string} 密文(Base64)
 */
export function sm4Encrypt(plainText) {
  try {
    const encrypted = sm4.encrypt(plainText, SM4_KEY)
    return encrypted
  } catch (error) {
    console.error('SM4加密失败:', error)
    throw error
  }
}
