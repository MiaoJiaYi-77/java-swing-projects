package service;

import dao.CreditApplicationDao;
import dao.CreditStandardDao;
import model.CreditApplication;
import model.CreditStandard;
import model.User;

import java.util.List;

public class CreditApplicationService {
    private CreditApplicationDao applicationDao;
    private CreditStandardDao standardDao;
    
    public CreditApplicationService() {
        this.applicationDao = new CreditApplicationDao();
        this.standardDao = new CreditStandardDao();
    }
    
    // 获取所有学分申请
    public List<CreditApplication> getAllApplications() {
        return applicationDao.getAllApplications();
    }
    
    // 根据状态获取学分申请
    public List<CreditApplication> getApplicationsByStatus(String status) {
        return applicationDao.getApplicationsByStatus(status);
    }
    
    // 根据成绩等级获取学分申请
    public List<CreditApplication> getApplicationsByGrade(String grade) {
        return applicationDao.getApplicationsByGrade(grade);
    }
    
    // 导出学分申请数据到CSV
    public String exportToCSV(List<CreditApplication> applications) {
        StringBuilder csv = new StringBuilder();
        
        // 添加表头
        csv.append("学号,姓名,类别,项目名称,申请分数,审核分数,成绩等级,审核状态,导师,申请时间,更新时间\n");
        
        // 添加数据行
        for (CreditApplication app : applications) {
            csv.append(String.format("%s,%s,%s,%s,%.1f,%s,%s,%s,%s,%s,%s\n",
                app.getStudentNumber(),
                app.getStudentName(),
                app.getCategory(),
                app.getItemName(),
                app.getAppliedScore(),
                app.getApprovedScore() != null ? String.format("%.1f", app.getApprovedScore()) : "",
                app.getGrade(),
                app.getStatus(),
                app.getTeacherName(),
                app.getCreatedAt(),
                app.getUpdatedAt()
            ));
        }
        
        return csv.toString();
    }
    
    // 创建学分申请
    public boolean createApplication(CreditApplication application) {
        // 验证必填字段
        if (application.getStudentId() <= 0 || application.getTeacherId() <= 0 ||
            application.getStandardId() <= 0 || application.getAppliedScore() <= 0 ||
            application.getContent() == null || application.getContent().trim().isEmpty()) {
            return false;
        }
        
        // 验证申请分数不超过最高分数
        CreditStandard standard = standardDao.getStandardById(application.getStandardId());
        if (standard == null || application.getAppliedScore() > standard.getMaxScore()) {
            return false;
        }
        
        return applicationDao.createApplication(application);
    }
    
    // 获取学生的导师
    public User getStudentTeacher(int studentId) {
        return applicationDao.getStudentTeacher(studentId);
    }
    
    /**
     * 获取教师名下的学分申请
     * @param teacherId 教师ID
     * @param searchType 搜索类型（学号、姓名、学院）
     * @param searchValue 搜索值
     * @param status 状态筛选
     * @return 申请列表
     */
    public List<CreditApplication> getTeacherApplications(int teacherId, String searchType, 
                                                        String searchValue, String status) {
        return applicationDao.getTeacherApplications(teacherId, searchType, searchValue, status);
    }
    
    /**
     * 根据详细信息获取申请
     * @param studentNumber 学号
     * @param category 类别
     * @param itemName 项目名称
     * @return 申请信息
     */
    public CreditApplication getApplicationByDetails(String studentNumber, String category, String itemName) {
        return applicationDao.getApplicationByDetails(studentNumber, category, itemName);
    }
    
    /**
     * 更新申请信息
     * @param application 申请对象
     * @return 更新是否成功
     */
    public boolean updateApplication(CreditApplication application) {
        // 计算成绩等级
        String grade = calculateGrade(application.getApprovedScore());
        application.setGrade(grade);
        
        return applicationDao.updateApplication(application);
    }
    
    /**
     * 计算成绩等级
     * @param score 认定分数
     * @return 成绩等级
     */
    private String calculateGrade(double score) {
        if (score >= 4.0) {
            return "优秀";
        } else if (score >= 3.0) {
            return "良好";
        } else if (score >= 2.0) {
            return "中等";
        } else if (score >= 1.0) {
            return "及格";
        } else {
            return "不及格";
        }
    }
} 