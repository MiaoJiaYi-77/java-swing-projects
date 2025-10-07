package school;


public class Student {
    private String sno;
    private String sname;
    private String ssex;
    private String sdept;
    private String dno;
    private String bbu;

    public Student(String sno, String sname, String ssex, String sdept, String dno, String bbu) {
        this.sno = sno;
        this.sname = sname;
        this.ssex = ssex;
        this.sdept = sdept;
        this.dno = dno;
        this.bbu = bbu;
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

    public String getSsex() {
        return ssex;
    }

    public void setSsex(String ssex) {
        this.ssex = ssex;
    }

    public String getSdept() {
        return sdept;
    }

    public void setSdept(String sdept) {
        this.sdept = sdept;
    }

    public String getDno() {
        return dno;
    }

    public void setDno(String dno) {
        this.dno = dno;
    }

    public String getBbu() {
        return bbu;
    }

    public void setBbu(String bbu) {
        this.bbu = bbu;
    }
}

