package model;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import java.math.BigDecimal;
import java.time.LocalDate;

public class IssueTransaction {
    private final IntegerProperty issueId = new SimpleIntegerProperty();
    private final IntegerProperty bookId = new SimpleIntegerProperty();
    private final IntegerProperty memberId = new SimpleIntegerProperty();
    private final ObjectProperty<LocalDate> dueDate = new SimpleObjectProperty<>();
    private final ObjectProperty<BigDecimal> fineAmount = new SimpleObjectProperty<>();
    private final StringProperty status = new SimpleStringProperty();

    public IssueTransaction(int issueId, int bookId, int memberId, LocalDate dueDate, BigDecimal fineAmount, String status) {
        this.issueId.set(issueId);
        this.bookId.set(bookId);
        this.memberId.set(memberId);
        this.dueDate.set(dueDate);
        this.fineAmount.set(fineAmount);
        this.status.set(status);
    }

    public int getIssueId() {
        return issueId.get();
    }

    public IntegerProperty issueIdProperty() {
        return issueId;
    }

    public int getBookId() {
        return bookId.get();
    }

    public IntegerProperty bookIdProperty() {
        return bookId;
    }

    public int getMemberId() {
        return memberId.get();
    }

    public IntegerProperty memberIdProperty() {
        return memberId;
    }

    public LocalDate getDueDate() {
        return dueDate.get();
    }

    public ObjectProperty<LocalDate> dueDateProperty() {
        return dueDate;
    }

    public BigDecimal getFineAmount() {
        return fineAmount.get();
    }

    public ObjectProperty<BigDecimal> fineAmountProperty() {
        return fineAmount;
    }

    public String getStatus() {
        return status.get();
    }

    public StringProperty statusProperty() {
        return status;
    }
}
