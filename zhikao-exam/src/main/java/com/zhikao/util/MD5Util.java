package com.zhikao.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;

/**
 * 密码加密工具：MD5(盐值 + 明文密码)。
 * 每个用户拥有独立随机盐值，即使两个用户密码相同，数据库中的密文也不同。
 */
public class MD5Util {

    private static final char[] HEX = "0123456789abcdef".toCharArray();
    private static final SecureRandom RANDOM = new SecureRandom();

    private MD5Util() {
    }

    public static String md5(String text) {
        try {
            MessageDigest digest = MessageDigest.getInstance("MD5");
            byte[] bytes = digest.digest(text.getBytes(StandardCharsets.UTF_8));
            char[] chars = new char[bytes.length * 2];
            for (int i = 0; i < bytes.length; i++) {
                int v = bytes[i] & 0xFF;
                chars[i * 2] = HEX[v >>> 4];
                chars[i * 2 + 1] = HEX[v & 0x0F];
            }
            return new String(chars);
        } catch (Exception e) {
            throw new IllegalStateException("MD5 计算失败", e);
        }
    }

    /** 对明文密码加盐后加密 */
    public static String encrypt(String rawPassword, String salt) {
        return md5(salt + rawPassword);
    }

    /** 生成 8 位随机盐值 */
    public static String generateSalt() {
        StringBuilder sb = new StringBuilder(8);
        for (int i = 0; i < 8; i++) {
            sb.append(HEX[RANDOM.nextInt(HEX.length)]);
        }
        return sb.toString();
    }
}
