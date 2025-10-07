package entity;

import java.util.Date;

public class Registration {
    private int id;
    private int userId;
    private int eventId;
    private Date registrationDate;
    private String status; // 待审核/已通过/已拒绝
    private String groupNumber; // 分组编号
    private String trackNumber; // 赛道编号
    private String result; // 比赛成绩
    private int ranking; // 排名

    public Registration() {}

    public Registration(int userId, int eventId) {
        this.userId = userId;
        this.eventId = eventId;
        this.registrationDate = new Date();
        this.status = "待审核";
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getEventId() {
        return eventId;
    }

    public void setEventId(int eventId) {
        this.eventId = eventId;
    }

    public Date getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(Date registrationDate) {
        this.registrationDate = registrationDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getGroupNumber() {
        return groupNumber;
    }

    public void setGroupNumber(String groupNumber) {
        this.groupNumber = groupNumber;
    }

    public String getTrackNumber() {
        return trackNumber;
    }

    public void setTrackNumber(String trackNumber) {
        this.trackNumber = trackNumber;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public int getRanking() {
        return ranking;
    }

    public void setRanking(int ranking) {
        this.ranking = ranking;
    }
} 