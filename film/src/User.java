public class User {
    private int id;
    private String username;
    private String password;
    private String nickname;
    private String phone;
    private String email;
    private String role;
    private boolean isVip;

    public User(int id, String username, String password, String role, boolean isVip) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
        this.isVip = isVip;
    }

    // Getters
    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getNickname() { return nickname; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public boolean isVip() { return isVip; }

    // Setters
    public void setNickname(String nickname) { this.nickname = nickname; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setEmail(String email) { this.email = email; }
} 