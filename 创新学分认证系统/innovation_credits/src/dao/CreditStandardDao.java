package dao;

import entity.CreditStandard;
import java.util.List;

public interface CreditStandardDao {
    // 添加认证标准
    boolean addStandard(CreditStandard standard);
    
    // 更新认证标准
    boolean updateStandard(CreditStandard standard);
    
    // 删除认证标准
    boolean deleteStandard(String standardId);
    
    // 根据ID获取认证标准
    CreditStandard getStandardById(String standardId);
    
    // 根据类型获取认证标准
    List<CreditStandard> getStandardsByType(String type);
    
    // 获取所有认证标准
    List<CreditStandard> getAllStandards();
} 