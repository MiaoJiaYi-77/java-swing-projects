import java.util.Date;

public class Bill {
    private Integer id;
    private Integer orderId;
    private Integer userId;
    private Integer movieId;
    private Integer screeningId;
    private Double amount;
    private Date createTime;
    
    // 非数据库字段，用于显示
    private String movieTitle;
    private String username;
    private String seatNumber;
    private Date screeningTime;
    
    // Getters and Setters
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public Integer getOrderId() {
        return orderId;
    }
    
    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }
    
    public Integer getUserId() {
        return userId;
    }
    
    public void setUserId(Integer userId) {
        this.userId = userId;
    }
    
    public Integer getMovieId() {
        return movieId;
    }
    
    public void setMovieId(Integer movieId) {
        this.movieId = movieId;
    }
    
    public Integer getScreeningId() {
        return screeningId;
    }
    
    public void setScreeningId(Integer screeningId) {
        this.screeningId = screeningId;
    }
    
    public Double getAmount() {
        return amount;
    }
    
    public void setAmount(Double amount) {
        this.amount = amount;
    }
    
    public Date getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
    
    public String getMovieTitle() {
        return movieTitle;
    }
    
    public void setMovieTitle(String movieTitle) {
        this.movieTitle = movieTitle;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getSeatNumber() {
        return seatNumber;
    }
    
    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
    }
    
    public Date getScreeningTime() {
        return screeningTime;
    }
    
    public void setScreeningTime(Date screeningTime) {
        this.screeningTime = screeningTime;
    }
} 