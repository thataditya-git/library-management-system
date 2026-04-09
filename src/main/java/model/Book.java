package model;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Book {
    private final IntegerProperty bookId = new SimpleIntegerProperty();
    private final StringProperty title = new SimpleStringProperty();
    private final StringProperty author = new SimpleStringProperty();
    private final StringProperty category = new SimpleStringProperty();
    private final IntegerProperty availableCopies = new SimpleIntegerProperty();

    public Book(int bookId, String title, String author, String category, int availableCopies) {
        this.bookId.set(bookId);
        this.title.set(title);
        this.author.set(author);
        this.category.set(category);
        this.availableCopies.set(availableCopies);
    }

    public int getBookId() {
        return bookId.get();
    }

    public IntegerProperty bookIdProperty() {
        return bookId;
    }

    public String getTitle() {
        return title.get();
    }

    public StringProperty titleProperty() {
        return title;
    }

    public String getAuthor() {
        return author.get();
    }

    public StringProperty authorProperty() {
        return author;
    }

    public String getCategory() {
        return category.get();
    }

    public StringProperty categoryProperty() {
        return category;
    }

    public int getAvailableCopies() {
        return availableCopies.get();
    }

    public IntegerProperty availableCopiesProperty() {
        return availableCopies;
    }
}
