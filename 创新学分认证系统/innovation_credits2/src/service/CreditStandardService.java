package service;

import dao.CreditStandardDao;
import model.CreditStandard;

import java.util.List;

public class CreditStandardService {
    private CreditStandardDao standardDao;
    
    public CreditStandardService() {
        this.standardDao = new CreditStandardDao();
    }
    
    // 获取所有认证标准
    public List<CreditStandard> getAllStandards() {
        return standardDao.getAllStandards();
    }
    
    // 根据类别获取认证标准
    public List<CreditStandard> getStandardsByCategory(String category) {
        return standardDao.getStandardsByCategory(category);
    }
    
    // 获取所有类别
    public List<String> getAllCategories() {
        return standardDao.getAllCategories();
    }
    
    // 根据ID获取认证标准
    public CreditStandard getStandardById(int standardId) {
        return standardDao.getStandardById(standardId);
    }
    
    // 添加认证标准
    public boolean addStandard(CreditStandard standard) {
        return standardDao.addStandard(standard);
    }
    
    // 更新认证标准
    public boolean updateStandard(CreditStandard standard) {
        return standardDao.updateStandard(standard);
    }
    
    // 删除认证标准
    public boolean deleteStandard(int standardId) {
        return standardDao.deleteStandard(standardId);
    }
} 