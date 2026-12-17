package library.model;

public class Student {
    private final String studentId;
    private final String name;
    private final String department;
    private final String contact;
    private final String email;

    public Student(String studentId, String name, String department, String contact, String email) {
        this.studentId = studentId;
        this.name = name;
        this.department = department;
        this.contact = contact;
        this.email = email;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getName() {
        return name;
    }

    public String getDepartment() {
        return department;
    }

    public String getContact() {
        return contact;
    }

    public String getEmail() {
        return email;
    }
}
