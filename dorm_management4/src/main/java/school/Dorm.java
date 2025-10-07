package school;


public class Dorm {
    private String dno;
    private String dpo;
    private String dphone;
    private String dcap;

    public Dorm(String dno, String dpo, String dphone, String dcap) {
        this.dno = dno;
        this.dpo = dpo;
        this.dphone = dphone;
        this.dcap = dcap;
    }

    public String getDno() {
        return dno;
    }

    public void setDno(String dno) {
        this.dno = dno;
    }

    public String getDpo() {
        return dpo;
    }

    public void setDpo(String dpo) {
        this.dpo = dpo;
    }

    public String getDphone() {
        return dphone;
    }

    public void setDphone(String dphone) {
        this.dphone = dphone;
    }

    public String getDcap() {
        return dcap;
    }

    public void setDcap(String dcap) {
        this.dcap = dcap;
    }
}

