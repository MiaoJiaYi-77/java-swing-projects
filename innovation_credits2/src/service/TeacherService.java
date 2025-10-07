package service;

import dao.TeacherDao;
import model.User;

import java.util.List;

public class TeacherService {
    private TeacherDao teacherDao;
    
    public TeacherService() {
        this.teacherDao = new TeacherDao();
    }
    
    // 添加教师
    public boolean addTeacher(User teacher) {
        // 验证必填字段
        if (teacher.getUsername() == null || teacher.getUsername().trim().isEmpty() ||
            teacher.getPassword() == null || teacher.getPassword().trim().isEmpty() ||
            teacher.getName() == null || teacher.getName().trim().isEmpty()) {
            return false;
        }
        
        // 检查用户名是否已存在
        if (teacherDao.isUsernameExists(teacher.getUsername())) {
            return false;
        }
        
        return teacherDao.addTeacher(teacher);
    }
    
    // 获取所有教师
    public List<User> getAllTeachers() {
        return teacherDao.getAllTeachers();
    }
    
    // 删除教师
    public boolean deleteTeacher(int teacherId) {
        return teacherDao.deleteTeacher(teacherId);
    }
} 