package models;

public class Student {
    private String id;
    private String firstname;
    private String lastname;
    private String programCode;
    private int year;
    private String gender;

    public Student(String id, String firstname, String lastname,
                   String programCode, int year, String gender) {
        this.id = id.trim();
        this.firstname = firstname.trim();
        this.lastname = lastname.trim();
        this.programCode = programCode.trim();
        this.year = year;
        this.gender = gender.trim();
    }

    public String getId() { return id; }
    public String getFirstname() { return firstname; }
    public String getLastname() { return lastname; }
    public String getProgramCode() { return programCode; }
    public int getYear() { return year; }
    public String getGender() { return gender; }

    public void setId(String id) { this.id = id.trim(); }
    public void setFirstname(String firstname) { this.firstname = firstname.trim(); }
    public void setLastname(String lastname) { this.lastname = lastname.trim(); }
    public void setProgramCode(String programCode) { this.programCode = programCode.trim(); }
    public void setYear(int year) { this.year = year; }
    public void setGender(String gender) { this.gender = gender.trim(); }

    public String toCsvLine() {
        return id + "," + firstname + "," + lastname + "," + programCode + "," + year + "," + gender;
    }

    @Override
    public String toString() {
        return id + " - " + firstname + " " + lastname;
    }
}
