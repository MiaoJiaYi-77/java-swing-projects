package service;

import dao.StudentDao;
import dao.TeacherDao;
import model.User;

import java.util.List;

public class StudentService {
    private StudentDao studentDao;
    private TeacherDao teacherDao;
    
    public StudentService() {
        this.studentDao = new StudentDao();
        this.teacherDao = new TeacherDao();
    }
    
    // 添加学生
    public boolean addStudent(User student) {
        // 验证必填字段
        if (student.getUsername() == null || student.getUsername().trim().isEmpty() ||
            student.getPassword() == null || student.getPassword().trim().isEmpty() ||
            student.getName() == null || student.getName().trim().isEmpty() ||
            student.getStudentId() == null || student.getStudentId().trim().isEmpty()) {
            return false;
        }
        
        // 检查用户名是否已存在
        if (studentDao.isUsernameExists(student.getUsername())) {
            return false;
        }
        
        return studentDao.addStudent(student);
    }
    
    // 获取所有学生
    public List<User> getAllStudents() {
        return studentDao.getAllStudents();
    }
    
    // 删除学生
    public boolean deleteStudent(int studentId) {
        return studentDao.deleteStudent(studentId);
    }
    
    // 分配导师
    public boolean assignTeacher(int studentId, int teacherId) {
        // 验证学生和教师是否存在
        List<User> students = studentDao.getAllStudents();
        List<User> teachers = teacherDao.getAllTeachers();
        
        boolean studentExists = students.stream().anyMatch(s -> s.getId() == studentId);
        boolean teacherExists = teachers.stream().anyMatch(t -> t.getId() == teacherId);
        
        if (!studentExists || !teacherExists) {
            return false;
        }
        
        return studentDao.assignTeacher(studentId, teacherId);
    }
    
    // 获取学生的导师
    public User getStudentTeacher(int studentId) {
        return studentDao.getStudentTeacher(studentId);
    }
} 