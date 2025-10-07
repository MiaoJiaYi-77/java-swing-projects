package com.edu.moral.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

public class PasswordUtil {
    
    private static final int SALT_LENGTH = 16;
    
    /**
     * 对密码进行加盐哈希处理
     * @param password 原始密码
     * @return 加盐哈希后的密码（格式：salt:hash）
     */
    public static String hashPassword(String password) {
        try {
            // 生成随机盐
            SecureRandom random = new SecureRandom();
            byte[] salt = new byte[SALT_LENGTH];
            random.nextBytes(salt);
            
            // 使用SHA-256算法进行哈希
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            md.update(password.getBytes());
            byte[] hashedPassword = md.digest();
            
            // 将盐和哈希值编码为Base64字符串
            String saltString = Base64.getEncoder().encodeToString(salt);
            String hashString = Base64.getEncoder().encodeToString(hashedPassword);
            
            // 返回格式：salt:hash
            return saltString + ":" + hashString;
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("哈希算法不可用", e);
        }
    }
    
    /**
     * 验证密码是否匹配
     * @param password 待验证的原始密码
     * @param storedHash 存储的哈希密码（格式：salt:hash）
     * @return 如果密码匹配返回true，否则返回false
     */
    public static boolean verifyPassword(String password, String storedHash) {
        try {
            // 解析存储的哈希值
            String[] parts = storedHash.split(":");
            if (parts.length != 2) {
                return false;
            }
            
            byte[] salt = Base64.getDecoder().decode(parts[0]);
            byte[] hash = Base64.getDecoder().decode(parts[1]);
            
            // 使用相同的盐和算法重新计算哈希值
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            md.update(password.getBytes());
            byte[] calculatedHash = md.digest();
            
            // 比较计算得到的哈希值与存储的哈希值
            if (calculatedHash.length != hash.length) {
                return false;
            }
            
            for (int i = 0; i < calculatedHash.length; i++) {
                if (calculatedHash[i] != hash[i]) {
                    return false;
                }
            }
            
            return true;
        } catch (Exception e) {
            return false;
        }
    }
} 