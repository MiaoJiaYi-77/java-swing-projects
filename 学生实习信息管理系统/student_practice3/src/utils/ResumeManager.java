package utils;

import entity.Resume;
import java.io.*;
import java.nio.file.*;
import java.util.UUID;

public class ResumeManager {
    private static final String UPLOAD_DIR = "uploads/resumes/";
    
    static {
        // 确保上传目录存在
        try {
            Files.createDirectories(Paths.get(UPLOAD_DIR));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    // 上传简历文件
    public static Resume uploadResume(Integer studentId, InputStream fileContent, String originalFileName) throws IOException {
        // 生成唯一文件名
        String fileExtension = originalFileName.substring(originalFileName.lastIndexOf("."));
        String newFileName = UUID.randomUUID().toString() + fileExtension;
        String filePath = UPLOAD_DIR + newFileName;
        
        // 保存文件
        Files.copy(fileContent, Paths.get(filePath), StandardCopyOption.REPLACE_EXISTING);
        
        // 创建简历记录
        return new Resume(studentId, filePath, originalFileName, fileExtension);
    }
    
    // 删除简历文件
    public static boolean deleteResume(String filePath) {
        try {
            return Files.deleteIfExists(Paths.get(filePath));
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // 获取简历文件
    public static byte[] getResumeContent(String filePath) throws IOException {
        return Files.readAllBytes(Paths.get(filePath));
    }
    
    // 更新简历文件
    public static Resume updateResume(Resume oldResume, InputStream newFileContent, String newFileName) throws IOException {
        // 删除旧文件
        deleteResume(oldResume.getFilePath());
        
        // 上传新文件
        return uploadResume(oldResume.getStudentId(), newFileContent, newFileName);
    }
} 