package utils;

import entity.Student;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentManager {
    
    // 添加学生
    public static boolean addStudent(Student student) {
        String sql = "INSERT INTO students (user_id, name, department, major, class_name, teacher, score, skills) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, student.getUserId());
            pstmt.setString(2, student.getName());
            pstmt.setString(3, student.getDepartment());
            pstmt.setString(4, student.getMajor());
            pstmt.setString(5, student.getClassName());
            pstmt.setInt(6, student.getTeacherId());
            pstmt.setFloat(7, student.getScore());
            pstmt.setString(8, student.getSkills());
            
            int rows = pstmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // 更新学生信息
    public static boolean updateStudent(Student student) {
        String sql = "UPDATE students SET name = ?, department = ?, major = ?, class_name = ?, " +
                    "teacher = ?, score = ?, skills = ? WHERE id = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, student.getName());
            pstmt.setString(2, student.getDepartment());
            pstmt.setString(3, student.getMajor());
            pstmt.setString(4, student.getClassName());
            pstmt.setInt(5, student.getTeacherId());
            pstmt.setFloat(6, student.getScore());
            pstmt.setString(7, student.getSkills());
            pstmt.setInt(8, student.getId());
            
            int rows = pstmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // 删除学生
    public static boolean deleteStudent(int studentId) {
        String sql = "DELETE FROM students WHERE id = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, studentId);
            
            int rows = pstmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // 获取所有学生
    public static List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT s.*, u.username as teacher_name FROM students s LEFT JOIN users u ON s.teacher = u.id";
        
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                students.add(createStudentFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return students;
    }
    
    // 按ID获取学生
    public static Student getStudentById(int studentId) {
        String sql = "SELECT s.*, u.username as teacher_name FROM students s LEFT JOIN users u ON s.teacher = u.id WHERE s.id = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, studentId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return createStudentFromResultSet(rs);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    // 搜索学生
    public static List<Student> searchStudents(String keyword) {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM students WHERE name LIKE ? OR department LIKE ? OR major LIKE ? OR class_name LIKE ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);
            pstmt.setString(4, searchPattern);
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                students.add(createStudentFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return students;
    }
    
    // 按姓名排序获取所有学生
    public static List<Student> getAllStudentsSortedByName() {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM students ORDER BY name";
        
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                students.add(createStudentFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return students;
    }
    
    // 按院系排序获取所有学生
    public static List<Student> getAllStudentsSortedByDepartment() {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM students ORDER BY department, name";
        
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                students.add(createStudentFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return students;
    }
    
    // 按成绩排序获取所有学生
    public static List<Student> getAllStudentsSortedByScore() {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM students ORDER BY score DESC, name";
        
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                students.add(createStudentFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return students;
    }
    
    // 按成绩升序获取所有学生
    public static List<Student> getAllStudentsSortedByScoreAsc() {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM students ORDER BY score ASC, name";
        
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                students.add(createStudentFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return students;
    }
    
    // 从ResultSet创建Student对象
    private static Student createStudentFromResultSet(ResultSet rs) throws SQLException {
        Student student = new Student();
        student.setId(rs.getInt("id"));
        student.setUserId(rs.getInt("user_id"));
        student.setName(rs.getString("name"));
        student.setDepartment(rs.getString("department"));
        student.setMajor(rs.getString("major"));
        student.setClassName(rs.getString("class_name"));
        student.setTeacherId(rs.getInt("teacher"));
        student.setTeacherName(rs.getString("teacher_name"));
        student.setScore(rs.getFloat("score"));
        student.setSkills(rs.getString("skills"));
        return student;
    }
} 