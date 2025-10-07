package school;

public class Building {
    private String bname;
    private String floors;
    private String manager;
    private String capacity;

    public Building(String bname, String floors, String manager, String capacity) {
        this.bname = bname;
        this.floors = floors;
        this.manager = manager;
        this.capacity = capacity;
    }

    public String getBname() {
        return bname;
    }

    public void setBname(String bname) {
        this.bname = bname;
    }

    public String getFloors() {
        return floors;
    }

    public void setFloors(String floors) {
        this.floors = floors;
    }

    public String getManager() {
        return manager;
    }

    public void setManager(String manager) {
        this.manager = manager;
    }

    public String getCapacity() {
        return capacity;
    }

    public void setCapacity(String capacity) {
        this.capacity = capacity;
    }
}
