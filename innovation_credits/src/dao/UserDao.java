package dao;

import entity.User;
import entity.Teacher;
import entity.Student;
import java.util.List;

public interface UserDao {
    // 用户登录
    User login(String username, String password);
    
    // 添加用户
    boolean addUser(User user);
    
    // 更新用户信息
    boolean updateUser(User user);
    
    // 删除用户
    boolean deleteUser(String userId);
    
    // 根据ID查询用户
    User getUserById(String userId);
    
    // 根据用户名查询用户
    User getUserByUsername(String username);
    
    // 查询所有用户
    List<User> getAllUsers();
    
    // 修改密码
    boolean updatePassword(String userId, String newPassword);

    // 添加教师
    boolean addTeacher(Teacher teacher);
    
    // 添加学生
    boolean addStudent(Student student);
    
    // 获取所有教师
    List<Teacher> getAllTeachers();
    
    // 获取所有学生
    List<Student> getAllStudents();
    
    // 根据学院获取教师列表
    List<Teacher> getTeachersByCollege(String college);
    
    // 根据学院获取学生列表
    List<Student> getStudentsByCollege(String college);
    
    // 分配导师
    boolean assignTeacher(String studentId, String teacherId);
    
    // 获取教师的学生列表
    List<Student> getStudentsByTeacher(String teacherId);
    
    // 获取未分配导师的学生列表
    List<Student> getUnassignedStudents();

    // 根据ID获取教师信息
    Teacher getTeacherById(String teacherId);
    
    // 根据ID获取学生信息
    Student getStudentById(String studentId);

    // 根据学号获取学生信息
    Student getStudentByStudentId(String studentId);
} 