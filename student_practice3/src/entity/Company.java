package entity;

/**
 * 企业实体类
 */
public class Company {
    private Integer id;
    private Integer userId;
    private String name;        // 单位名称
    private String address;     // 地址
    private String description; // 公司描述
    
    public Company() {
    }
    
    public Company(Integer userId, String name, String address, String description) {
        this.userId = userId;
        this.name = name;
        this.address = address;
        this.description = description;
    }
    
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public Integer getUserId() {
        return userId;
    }
    
    public void setUserId(Integer userId) {
        this.userId = userId;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
} 