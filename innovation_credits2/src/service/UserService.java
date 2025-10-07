package service;

import dao.UserDao;
import model.User;
import java.util.List;

public class UserService {
    private UserDao userDao;
    
    public UserService() {
        this.userDao = new UserDao();
    }
    
    /**
     * 更新用户信息
     * @param user 用户对象
     * @param oldPassword 原密码（如果要修改密码则必填）
     * @param newPassword 新密码（如果要修改密码则必填）
     * @return 更新是否成功
     */
    public boolean updateUser(User user, String oldPassword, String newPassword) {
        // 如果要修改密码，先验证原密码
        if (newPassword != null && !newPassword.isEmpty()) {
            if (!userDao.verifyPassword(user.getId(), oldPassword)) {
                return false;
            }
            return userDao.updateUser(user, newPassword, true);
        }
        
        // 不修改密码，只更新基本信息
        return userDao.updateUser(user, oldPassword, false);
    }
    
    /**
     * 验证用户密码
     * @param userId 用户ID
     * @param password 密码
     * @return 密码是否正确
     */
    public boolean verifyPassword(int userId, String password) {
        return userDao.verifyPassword(userId, password);
    }
    
    // 用户登录
    public User login(String username, String password) {
        return userDao.login(username, password);
    }
    
    // 更新用户信息
    public boolean updateUser(User user, String oldPassword) {
        return userDao.updateUser(user, oldPassword, false);
    }

    // 获取所有教师
    public List<User> getAllTeachers() {
        return userDao.getAllTeachers();
    }

    // 获取所有学生
    public List<User> getAllStudents() {
        return userDao.getAllStudents();
    }

    // 获取学生的导师
    public User getStudentTeacher(int studentId) {
        return userDao.getStudentTeacher(studentId);
    }

    // 添加教师
    public boolean addTeacher(User teacher) {
        teacher.setRole("teacher");
        return userDao.addUser(teacher);
    }

    // 修改教师信息
    public boolean updateTeacher(User teacher) {
        return userDao.updateUser(teacher);
    }

    // 删除教师
    public boolean deleteTeacher(int teacherId) {
        return userDao.deleteUser(teacherId);
    }

    // 添加学生
    public boolean addStudent(User student) {
        student.setRole("student");
        return userDao.addUser(student);
    }

    // 修改学生信息
    public boolean updateStudent(User student) {
        return userDao.updateUser(student);
    }

    // 删除学生
    public boolean deleteStudent(int studentId) {
        return userDao.deleteUser(studentId);
    }

    // 分配导师
    public boolean assignTeacher(int studentId, int teacherId) {
        return userDao.assignTeacher(studentId, teacherId);
    }

    // 根据ID获取用户
    public User getUserById(int userId) {
        return userDao.getUserById(userId);
    }
} 