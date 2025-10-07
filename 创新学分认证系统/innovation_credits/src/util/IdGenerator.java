package util;

import java.util.UUID;

public class IdGenerator {
    public static String generateId() {
        return UUID.randomUUID().toString().replace("-", "");
    }
    
    public static String generateStudentId(String college, String grade) {
        // 生成8位学号：2位学院代码 + 2位年级 + 4位序号
        return String.format("%s%s%04d", 
            college.substring(0, 2),
            grade.substring(2, 4),
            (int)(Math.random() * 10000));
    }
    
    public static String generateTeacherId(String college) {
        // 生成6位教师工号：2位学院代码 + 4位序号
        return String.format("%s%04d",
            college.substring(0, 2),
            (int)(Math.random() * 10000));
    }
} 