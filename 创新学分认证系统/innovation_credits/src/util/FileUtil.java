package util;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public class FileUtil {
    private static final String UPLOAD_DIR = "uploads";
    
    static {
        // 创建上传目录
        try {
            Files.createDirectories(Paths.get(UPLOAD_DIR));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public static String saveFile(File sourceFile, String fileName) throws IOException {
        // 生成唯一文件名
        String uniqueFileName = System.currentTimeMillis() + "_" + fileName;
        Path targetPath = Paths.get(UPLOAD_DIR, uniqueFileName);
        
        // 复制文件到目标位置
        Files.copy(sourceFile.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);
        
        return targetPath.toString();
    }
    
    public static File getFile(String filePath) {
        return new File(filePath);
    }
    
    public static boolean deleteFile(String filePath) {
        File file = new File(filePath);
        return file.delete();
    }
} 