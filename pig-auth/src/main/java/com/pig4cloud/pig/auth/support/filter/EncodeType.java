package com.pig4cloud.pig.auth.support.filter;

/**
 * 登录密码加密算法枚举
 * <p>
 * AES：使用 16 字节 UTF-8 字符串作为密钥，CFB / NoPadding 模式，IV 等于密钥。<br>
 * SM4：国密 SM4 算法，使用 32 位 HEX 字符串作为密钥（解码后 16 字节）。
 */
public enum EncodeType {

    /** AES 算法（默认） */
    AES,
    /** 国密 SM4 算法 */
    SM4

}
