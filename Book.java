package library.model;

public class Book {
    private final String bookId;
    private final String title;
    private final String author;
    private final String category;
    private final String publisher;
    private final int quantity;
    private final int available;

    public Book(String bookId, String title, String author, String category,
                String publisher, int quantity, int available) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.category = category;
        this.publisher = publisher;
        this.quantity = quantity;
        this.available = available;
    }

    public String getBookId() {
        return bookId;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getCategory() {
        return category;
    }

    public String getPublisher() {
        return publisher;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getAvailable() {
        return available;
    }
}
