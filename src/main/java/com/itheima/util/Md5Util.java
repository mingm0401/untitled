package com.itheima.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * MD5 密码加密工具
 */
public class Md5Util {

    private static final String SALT = "shetuan"; // 盐，防彩虹表

    /** 加密：MD5(原文 + 盐) */
    public static String encrypt(String raw) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest((raw + SALT).getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    /** 验证 */
    public static boolean verify(String raw, String encrypted) {
        return encrypt(raw).equals(encrypted);
    }
}
