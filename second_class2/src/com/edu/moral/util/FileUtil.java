package com.edu.moral.util;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.nio.file.*;
import java.util.UUID;

/**
 * 文件工具类，用于处理文件操作
 */
public class FileUtil {
    
    // 系统临时文件夹路径
    private static final String TEMP_DIR = System.getProperty("java.io.tmpdir");
    
    // 应用上传文件存储路径
    private static final String UPLOAD_DIR = "uploads";
    
    /**
     * 获取上传文件存储目录
     * @return 上传文件存储目录
     */
    public static String getUploadDir() {
        File dir = new File(UPLOAD_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir.getAbsolutePath();
    }
    
    /**
     * 生成唯一文件名
     * @param originalFilename 原始文件名
     * @return 唯一文件名
     */
    public static String generateUniqueFilename(String originalFilename) {
        String extension = "";
        if (originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        return UUID.randomUUID().toString() + extension;
    }
    
    /**
     * 保存上传的文件
     * @param file 上传的文件
     * @param studentId 学生ID
     * @param scoreType 分数类型
     * @return 保存后的文件路径
     * @throws IOException 如果保存失败
     */
    public static String saveUploadedFile(File file, String studentId, String scoreType) throws IOException {
        String uploadDir = getUploadDir();
        
        // 创建学生目录
        File studentDir = new File(uploadDir + File.separator + studentId);
        if (!studentDir.exists()) {
            studentDir.mkdirs();
        }
        
        // 生成唯一文件名
        String uniqueFilename = generateUniqueFilename(file.getName());
        String destPath = studentDir.getAbsolutePath() + File.separator + scoreType + "_" + uniqueFilename;
        
        // 复制文件
        copyFile(file.getAbsolutePath(), destPath);
        
        return destPath;
    }
    
    /**
     * 复制文件
     * @param sourcePath 源文件路径
     * @param destPath 目标文件路径
     * @throws IOException 如果复制失败
     */
    public static void copyFile(String sourcePath, String destPath) throws IOException {
        Path source = Paths.get(sourcePath);
        Path dest = Paths.get(destPath);
        Files.copy(source, dest, StandardCopyOption.REPLACE_EXISTING);
    }
    
    /**
     * 删除文件
     * @param filePath 文件路径
     * @return 是否删除成功
     */
    public static boolean deleteFile(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return false;
        }
        
        File file = new File(filePath);
        return file.exists() && file.delete();
    }
    
    /**
     * 打开文件
     * @param filePath 文件路径
     * @throws IOException 如果打开失败
     */
    public static void openFile(String filePath) throws IOException {
        if (Desktop.isDesktopSupported()) {
            Desktop desktop = Desktop.getDesktop();
            if (desktop.isSupported(Desktop.Action.OPEN)) {
                desktop.open(new File(filePath));
            } else {
                throw new IOException("系统不支持打开此类型文件");
            }
        } else {
            throw new IOException("系统不支持打开文件功能");
        }
    }
    
    /**
     * 获取文件扩展名
     * @param filename 文件名
     * @return 文件扩展名
     */
    public static String getFileExtension(String filename) {
        if (filename == null || filename.isEmpty() || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf(".") + 1);
    }
    
    /**
     * 判断文件是否为图片
     * @param filename 文件名
     * @return 是否为图片
     */
    public static boolean isImageFile(String filename) {
        String ext = getFileExtension(filename).toLowerCase();
        return ext.equals("jpg") || ext.equals("jpeg") || 
               ext.equals("png") || ext.equals("gif") || 
               ext.equals("bmp");
    }
    
    /**
     * 判断文件是否为PDF
     * @param filename 文件名
     * @return 是否为PDF
     */
    public static boolean isPdfFile(String filename) {
        return getFileExtension(filename).toLowerCase().equals("pdf");
    }
    
    /**
     * 判断文件是否为文档
     * @param filename 文件名
     * @return 是否为文档
     */
    public static boolean isDocumentFile(String filename) {
        String ext = getFileExtension(filename).toLowerCase();
        return ext.equals("doc") || ext.equals("docx") || 
               ext.equals("xls") || ext.equals("xlsx") || 
               ext.equals("ppt") || ext.equals("pptx") || 
               ext.equals("txt") || ext.equals("pdf");
    }
} 