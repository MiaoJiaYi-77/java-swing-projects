package school;


import java.util.Date;

public class Absent {
    private String sno;
    private String sname;
    private String dno;
    private Date atime;
    private String areason;

    public Absent() {}

    public Absent(String sno, String sname, String dno, Date atime, String areason) {
        this.sno = sno;
        this.sname = sname;
        this.dno = dno;
        this.atime = atime;
        this.areason = areason;
    }

    public String getSno() {
        return sno;
    }

    public void setSno(String sno) {
        this.sno = sno;
    }

    public String getSname() {
        return sname;
    }

    public void setSname(String sname) {
        this.sname = sname;
    }

    public String getDno() {
        return dno;
    }

    public void setDno(String dno) {
        this.dno = dno;
    }

    public Date getAtime() {
        return atime;
    }

    public void setAtime(Date atime) {
        this.atime = atime;
    }

    public String getAreason() {
        return areason;
    }

    public void setAreason(String areason) {
        this.areason = areason;
    }
}

