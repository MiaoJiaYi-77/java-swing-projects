package dao;

import entity.CreditApplication;
import java.util.List;

public interface CreditApplicationDao {
    // 添加学分申请
    boolean addApplication(CreditApplication application);
    
    // 更新学分申请
    boolean updateApplication(CreditApplication application);
    
    // 删除学分申请
    boolean deleteApplication(String applicationId);
    
    // 根据ID查询学分申请
    CreditApplication getApplicationById(String applicationId);
    
    // 根据学生ID查询学分申请
    List<CreditApplication> getApplicationsByStudentId(String studentId);
    
    // 根据教师ID查询学分申请
    List<CreditApplication> getApplicationsByTeacherId(String teacherId);
    
    // 根据状态查询学分申请
    List<CreditApplication> getApplicationsByStatus(String status);
    
    // 根据成绩等级查询学分申请
    List<CreditApplication> getApplicationsByGrade(String grade);
    
    // 查询所有学分申请
    List<CreditApplication> getAllApplications();
    
    // 审核学分申请
    boolean reviewApplication(String applicationId, double approvedCredits, 
                           String grade, String status, String comment);

    // 根据学生ID获取申请
    List<CreditApplication> getApplicationsByStudent(String studentId);

    // 根据教师ID和状态查询学分申请
    List<CreditApplication> getApplicationsByTeacherIdAndStatus(String teacherId, String status);

    // 根据条件查询学分申请
    List<CreditApplication> getApplicationsByConditions(String teacherId, String status, 
                                                      String grade, String college, 
                                                      String studentName, String studentId);
} 