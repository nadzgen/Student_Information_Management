package models;

public class Program {
    private String code;
    private String name;
    private String collegeCode;

    public Program(String code, String name, String collegeCode) {
        this.code = code.trim();
        this.name = name.trim();
        this.collegeCode = collegeCode.trim();
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public String getCollegeCode() { return collegeCode; }
    public void setCode(String code) { this.code = code.trim(); }
    public void setName(String name) { this.name = name.trim(); }
    public void setCollegeCode(String collegeCode) { this.collegeCode = collegeCode.trim(); }

    public String toCsvLine() {
        return code + "," + name + "," + collegeCode;
    }

    @Override
    public String toString() { return code + " - " + name; }
}
