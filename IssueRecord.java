package library.model;

import java.sql.Date;

public class IssueRecord {
    private final int id;
    private final String studentId;
    private final String studentName;
    private final String bookId;
    private final String bookTitle;
    private final Date issueDate;
    private final Date dueDate;
    private final Date returnDate;
    private final String status;

    public IssueRecord(int id, String studentId, String studentName, String bookId, String bookTitle,
                       Date issueDate, Date dueDate, Date returnDate, String status) {
        this.id = id;
        this.studentId = studentId;
        this.studentName = studentName;
        this.bookId = bookId;
        this.bookTitle = bookTitle;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getBookId() {
        return bookId;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public Date getIssueDate() {
        return issueDate;
    }

    public Date getDueDate() {
        return dueDate;
    }

    public Date getReturnDate() {
        return returnDate;
    }

    public String getStatus() {
        return status;
    }
}
