package models;

public class College {
    private String code;
    private String name;

    public College(String code, String name) {
        this.code = code.trim();
        this.name = name.trim();
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public void setCode(String code) { this.code = code.trim(); }
    public void setName(String name) { this.name = name.trim(); }

    public String toCsvLine() {
        return code + "," + name;
    }

    @Override
    public String toString() { return code + " - " + name; }
}
