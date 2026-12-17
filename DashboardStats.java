package library.model;

public class DashboardStats {
    private final int totalBooks;
    private final int issuedBooks;
    private final int availableBooks;
    private final int registeredStudents;

    public DashboardStats(int totalBooks, int issuedBooks, int availableBooks, int registeredStudents) {
        this.totalBooks = totalBooks;
        this.issuedBooks = issuedBooks;
        this.availableBooks = availableBooks;
        this.registeredStudents = registeredStudents;
    }

    public int getTotalBooks() {
        return totalBooks;
    }

    public int getIssuedBooks() {
        return issuedBooks;
    }

    public int getAvailableBooks() {
        return availableBooks;
    }

    public int getRegisteredStudents() {
        return registeredStudents;
    }
}
