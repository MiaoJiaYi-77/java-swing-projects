package entity;

import java.util.Date;

public class CreditStandard {
    private String id;
    private String type;
    private String name;
    private String description;
    private double maxCredits;
    private Date createdAt;

    public CreditStandard() {}

    public CreditStandard(String id, String type, String name, String description, double maxCredits) {
        this.id = id;
        this.type = type;
        this.name = name;
        this.description = description;
        this.maxCredits = maxCredits;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getMaxCredits() {
        return maxCredits;
    }

    public void setMaxCredits(double maxCredits) {
        this.maxCredits = maxCredits;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return this.name;
    }
} 