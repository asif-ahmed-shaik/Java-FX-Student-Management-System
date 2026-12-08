/**
 * Data model for a single student record.
 * Provides helper methods to serialize / deserialize one CSV line.
 */
public class Student {

    private final String rollNo;
    private final String name;
    private final String department;
    private final String year;
    private final String email;
    private final double cgpa;

    public Student(String rollNo, String name, String department,
                   String year, String email, double cgpa) {
        this.rollNo = rollNo;
        this.name = name;
        this.department = department;
        this.year = year;
        this.email = email;
        this.cgpa = cgpa;
    }

    public String getRollNo()     { return rollNo; }
    public String getName()       { return name; }
    public String getDepartment() { return department; }
    public String getYear()       { return year; }
    public String getEmail()      { return email; }
    public double getCgpa()       { return cgpa; }

    // Converts object to one CSV row (commas inside text are replaced by a space)
    public String toCSV() {
        return clean(rollNo) + "," + clean(name) + "," + clean(department) + ","
                + clean(year) + "," + clean(email) + "," + cgpa;
    }

    // Parses one CSV row back into a Student object
    // Throws IllegalArgumentException for a malformed line
    public static Student fromCSV(String line) {
        String[] p = line.split(",", -1);
        if (p.length != 6) {
            throw new IllegalArgumentException("Invalid record: " + line);
        }
        return new Student(p[0].trim(), p[1].trim(), p[2].trim(),
                p[3].trim(), p[4].trim(), Double.parseDouble(p[5].trim()));
    }

    private static String clean(String text) {
        return text.replace(",", " ").trim();
    }
}
