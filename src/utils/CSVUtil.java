package utils;

import models.College;
import models.Program;
import models.Student;

import java.io.*;
import java.util.*;

public class CSVUtil {

    private static String DATA_DIR = "data/";

    public static void setDataDir(String dir) {
        DATA_DIR = dir;
        if (!DATA_DIR.endsWith("/") && !DATA_DIR.endsWith(File.separator)) {
            DATA_DIR += File.separator;
        }
    }

    public static String getDataDir() { return DATA_DIR; }

    // ==================== COLLEGE ====================

    public static List<College> loadColleges() {
        List<College> list = new ArrayList<>();
        File f = new File(DATA_DIR + "college.csv");
        if (!f.exists()) return list;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            boolean first = true;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                if (first) { first = false; continue; } // skip header
                String[] parts = line.split(",", 2);
                if (parts.length == 2) {
                    list.add(new College(parts[0].trim(), parts[1].trim()));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static void saveColleges(List<College> colleges) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(DATA_DIR + "college.csv"))) {
            pw.println("code,name");
            for (College c : colleges) {
                pw.println(c.toCsvLine());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ==================== PROGRAM ====================

    public static List<Program> loadPrograms() {
        List<Program> list = new ArrayList<>();
        File f = new File(DATA_DIR + "program.csv");
        if (!f.exists()) return list;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            boolean first = true;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                if (first) { first = false; continue; } // skip header
                String[] parts = line.split(",", 3);
                if (parts.length == 3) {
                    list.add(new Program(parts[0].trim(), parts[1].trim(), parts[2].trim()));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static void savePrograms(List<Program> programs) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(DATA_DIR + "program.csv"))) {
            pw.println("code,name,collegeCode");
            for (Program p : programs) {
                pw.println(p.toCsvLine());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ==================== STUDENT ====================

    public static List<Student> loadStudents() {
        List<Student> list = new ArrayList<>();
        File f = new File(DATA_DIR + "student.csv");
        if (!f.exists()) return list;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            boolean first = true;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                if (first) { first = false; continue; } // skip header
                String[] parts = line.split(",", 6);
                if (parts.length == 6) {
                    try {
                        int year = Integer.parseInt(parts[4].trim());
                        list.add(new Student(parts[0].trim(), parts[1].trim(), parts[2].trim(),
                                parts[3].trim(), year, parts[5].trim()));
                    } catch (NumberFormatException e) {
                        // skip malformed
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static void saveStudents(List<Student> students) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(DATA_DIR + "student.csv"))) {
            pw.println("id,firstname,lastname,programCode,year,gender");
            for (Student s : students) {
                pw.println(s.toCsvLine());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
