import dao.LibraryDAO;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import model.Book;
import model.IssueTransaction;
import model.Member;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Map;

public class Main extends Application {
    private final LibraryDAO dao = new LibraryDAO(() -> DBConnection.getInstance().getConnection());

    private final ObservableList<Book> booksData = FXCollections.observableArrayList();
    private final ObservableList<Member> membersData = FXCollections.observableArrayList();
    private final ObservableList<IssueTransaction> overdueData = FXCollections.observableArrayList();

    @Override
    public void start(Stage stage) {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-root");

        Label header = new Label("Library Management System");
        header.getStyleClass().add("app-header");
        header.setMaxWidth(Double.MAX_VALUE);
        header.setPadding(new Insets(14, 18, 14, 18));
        root.setTop(header);

        TabPane tabs = new TabPane(
                createBooksTab(),
                createMembersTab(),
                createIssueReturnTab(),
                createOverdueTab(),
                createAnalyticsTab()
        );
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        root.setCenter(tabs);

        Scene scene = new Scene(root, 1100, 720);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        stage.setTitle("Library Management System");
        stage.setScene(scene);
        stage.show();

        Platform.runLater(this::refreshBooks);
    }

    private Tab createBooksTab() {
        Tab tab = new Tab("📚 Books");

        TableView<Book> table = new TableView<>(booksData);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Book, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("bookId"));
        idCol.setMaxWidth(90);

        TableColumn<Book, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));

        TableColumn<Book, String> authorCol = new TableColumn<>("Author");
        authorCol.setCellValueFactory(new PropertyValueFactory<>("author"));

        TableColumn<Book, String> catCol = new TableColumn<>("Category");
        catCol.setCellValueFactory(new PropertyValueFactory<>("category"));
        catCol.setMaxWidth(170);

        TableColumn<Book, Integer> availCol = new TableColumn<>("Available");
        availCol.setCellValueFactory(new PropertyValueFactory<>("availableCopies"));
        availCol.setMaxWidth(120);

        table.getColumns().addAll(idCol, titleCol, authorCol, catCol, availCol);

        TextField searchField = new TextField();
        searchField.setPromptText("Search by title or author…");
        searchField.setPrefWidth(360);

        Button searchBtn = new Button("Search");
        Button showAllBtn = new Button("Show All");
        searchBtn.getStyleClass().add("primary-btn");
        showAllBtn.getStyleClass().add("secondary-btn");

        searchBtn.setOnAction(e -> {
            String kw = searchField.getText() == null ? "" : searchField.getText().trim();
            if (kw.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Search", "Please enter a keyword.");
                return;
            }
            try {
                var byTitle = dao.searchBooksByTitle(kw);
                var byAuthor = dao.searchBooksByAuthor(kw);
                booksData.setAll(byTitle);
                for (Book b : byAuthor) {
                    boolean exists = booksData.stream().anyMatch(x -> x.getBookId() == b.getBookId());
                    if (!exists) booksData.add(b);
                }
            } catch (SQLException ex) {
                showDbError("Search failed", ex);
            }
        });

        showAllBtn.setOnAction(e -> refreshBooks());

        HBox searchBar = new HBox(10, searchField, searchBtn, showAllBtn);
        searchBar.setAlignment(Pos.CENTER_LEFT);
        searchBar.setPadding(new Insets(10));
        searchBar.getStyleClass().add("card");

        // Add book form
        TextField title = new TextField();
        title.setPromptText("Title");
        TextField author = new TextField();
        author.setPromptText("Author");
        TextField publisher = new TextField();
        publisher.setPromptText("Publisher");
        TextField category = new TextField();
        category.setPromptText("Category");
        TextField copies = new TextField();
        copies.setPromptText("Copies");
        copies.setPrefWidth(100);

        Button addBtn = new Button("Add Book");
        addBtn.getStyleClass().add("primary-btn");
        addBtn.setOnAction(e -> {
            try {
                String t = req(title, "Title");
                String a = req(author, "Author");
                String p = req(publisher, "Publisher");
                String c = req(category, "Category");
                int n = Integer.parseInt(req(copies, "Copies"));
                if (n <= 0) throw new NumberFormatException("Copies must be > 0");
                dao.addBook(t, a, p, c, n);
                clear(title, author, publisher, category, copies);
                refreshBooks();
                showAlert(Alert.AlertType.INFORMATION, "Books", "Book added successfully.");
            } catch (NumberFormatException nfe) {
                showAlert(Alert.AlertType.ERROR, "Books", "Invalid copies value.");
            } catch (IllegalArgumentException iae) {
                showAlert(Alert.AlertType.WARNING, "Books", iae.getMessage());
            } catch (SQLException ex) {
                showDbError("Add book failed", ex);
            }
        });

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.addRow(0, labeled("Title", title), labeled("Author", author), labeled("Publisher", publisher));
        form.addRow(1, labeled("Category", category), labeled("Copies", copies), addBtn);
        form.setPadding(new Insets(12));
        form.getStyleClass().add("card");

        VBox layout = new VBox(10, searchBar, table, form);
        layout.setPadding(new Insets(12));
        VBox.setVgrow(table, Priority.ALWAYS);

        tab.setContent(layout);
        return tab;
    }

    private Tab createMembersTab() {
        Tab tab = new Tab("🧑 Members");

        TableView<Member> table = new TableView<>(membersData);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Member, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("memberId"));
        idCol.setMaxWidth(90);

        TableColumn<Member, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Member, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));

        TableColumn<Member, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));
        phoneCol.setMaxWidth(160);

        TableColumn<Member, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setMaxWidth(140);

        table.getColumns().addAll(idCol, nameCol, emailCol, phoneCol, statusCol);

        Button loadBtn = new Button("Load Members");
        loadBtn.getStyleClass().add("secondary-btn");
        loadBtn.setOnAction(e -> refreshMembers());

        HBox top = new HBox(loadBtn);
        top.setAlignment(Pos.CENTER_LEFT);
        top.setPadding(new Insets(10));
        top.getStyleClass().add("card");

        TextField name = new TextField();
        name.setPromptText("Name");
        TextField email = new TextField();
        email.setPromptText("Email");
        TextField phone = new TextField();
        phone.setPromptText("Phone");

        Button regBtn = new Button("Register");
        regBtn.getStyleClass().add("primary-btn");
        regBtn.setOnAction(e -> {
            try {
                String n = req(name, "Name");
                String em = req(email, "Email");
                String ph = req(phone, "Phone");
                dao.registerMember(n, em, ph);
                clear(name, email, phone);
                refreshMembers();
                showAlert(Alert.AlertType.INFORMATION, "Members", "Member registered successfully.");
            } catch (IllegalArgumentException iae) {
                showAlert(Alert.AlertType.WARNING, "Members", iae.getMessage());
            } catch (SQLException ex) {
                showDbError("Register member failed", ex);
            }
        });

        HBox form = new HBox(10, name, email, phone, regBtn);
        form.setAlignment(Pos.CENTER_LEFT);
        form.setPadding(new Insets(12));
        form.getStyleClass().add("card");
        HBox.setHgrow(name, Priority.ALWAYS);
        HBox.setHgrow(email, Priority.ALWAYS);

        VBox layout = new VBox(10, top, table, form);
        layout.setPadding(new Insets(12));
        VBox.setVgrow(table, Priority.ALWAYS);

        tab.setContent(layout);
        return tab;
    }

    private Tab createIssueReturnTab() {
        Tab tab = new Tab("🔁 Issue / Return");

        // Issue section
        TextField bookId = new TextField();
        bookId.setPromptText("Book ID");
        TextField memberId = new TextField();
        memberId.setPromptText("Member ID");
        TextField adminId = new TextField();
        adminId.setPromptText("Admin ID");
        TextField days = new TextField();
        days.setPromptText("Loan Days");

        Button issueBtn = new Button("Issue Book");
        issueBtn.getStyleClass().add("primary-btn");
        issueBtn.setOnAction(e -> {
            try {
                int b = Integer.parseInt(req(bookId, "Book ID"));
                int m = Integer.parseInt(req(memberId, "Member ID"));
                int a = Integer.parseInt(req(adminId, "Admin ID"));
                int d = Integer.parseInt(req(days, "Loan Days"));
                dao.issueBook(b, m, a, d);
                clear(bookId, memberId, adminId, days);
                refreshBooks();
                showAlert(Alert.AlertType.INFORMATION, "Issue", "Book issued successfully.");
            } catch (NumberFormatException nfe) {
                showAlert(Alert.AlertType.ERROR, "Issue", "Please enter valid numeric values.");
            } catch (IllegalArgumentException iae) {
                showAlert(Alert.AlertType.WARNING, "Issue", iae.getMessage());
            } catch (SQLException ex) {
                showDbError("Issue failed", ex);
            }
        });

        GridPane issueForm = new GridPane();
        issueForm.setHgap(10);
        issueForm.setVgap(10);
        issueForm.addRow(0, labeled("Book ID", bookId), labeled("Member ID", memberId), labeled("Admin ID", adminId), labeled("Loan Days", days), issueBtn);
        issueForm.setPadding(new Insets(12));
        issueForm.getStyleClass().add("card");

        Label issueTitle = new Label("Issue a Book");
        issueTitle.getStyleClass().add("section-title");

        // Return section
        TextField issueId = new TextField();
        issueId.setPromptText("Issue ID");

        Button returnBtn = new Button("Return Book");
        returnBtn.getStyleClass().add("primary-btn");
        returnBtn.setOnAction(e -> {
            try {
                int id = Integer.parseInt(req(issueId, "Issue ID"));
                dao.returnBook(id);
                clear(issueId);
                refreshBooks();
                refreshOverdue();
                showAlert(Alert.AlertType.INFORMATION, "Return", "Book returned successfully.");
            } catch (NumberFormatException nfe) {
                showAlert(Alert.AlertType.ERROR, "Return", "Please enter a valid Issue ID.");
            } catch (IllegalArgumentException iae) {
                showAlert(Alert.AlertType.WARNING, "Return", iae.getMessage());
            } catch (SQLException ex) {
                showDbError("Return failed", ex);
            }
        });

        Button markOverdueBtn = new Button("Mark All Overdue");
        markOverdueBtn.getStyleClass().add("secondary-btn");
        markOverdueBtn.setOnAction(e -> {
            try {
                dao.markAllOverdue();
                refreshOverdue();
                showAlert(Alert.AlertType.INFORMATION, "Overdue", "Overdue marking completed.");
            } catch (SQLException ex) {
                showDbError("Mark overdue failed", ex);
            }
        });

        HBox returnForm = new HBox(10, labeled("Issue ID", issueId), returnBtn, markOverdueBtn);
        returnForm.setAlignment(Pos.CENTER_LEFT);
        returnForm.setPadding(new Insets(12));
        returnForm.getStyleClass().add("card");

        Label returnTitle = new Label("Return a Book");
        returnTitle.getStyleClass().add("section-title");

        VBox layout = new VBox(12, issueTitle, issueForm, returnTitle, returnForm);
        layout.setPadding(new Insets(12));

        tab.setContent(layout);
        return tab;
    }

    private Tab createOverdueTab() {
        Tab tab = new Tab("⏰ Overdue");

        TableView<IssueTransaction> table = new TableView<>(overdueData);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<IssueTransaction, Integer> issueIdCol = new TableColumn<>("Issue ID");
        issueIdCol.setCellValueFactory(new PropertyValueFactory<>("issueId"));
        issueIdCol.setMaxWidth(110);

        TableColumn<IssueTransaction, Integer> bookIdCol = new TableColumn<>("Book ID");
        bookIdCol.setCellValueFactory(new PropertyValueFactory<>("bookId"));
        bookIdCol.setMaxWidth(110);

        TableColumn<IssueTransaction, Integer> memberIdCol = new TableColumn<>("Member ID");
        memberIdCol.setCellValueFactory(new PropertyValueFactory<>("memberId"));
        memberIdCol.setMaxWidth(120);

        TableColumn<IssueTransaction, LocalDate> dueDateCol = new TableColumn<>("Due Date");
        dueDateCol.setCellValueFactory(new PropertyValueFactory<>("dueDate"));
        dueDateCol.setMaxWidth(160);

        TableColumn<IssueTransaction, BigDecimal> fineCol = new TableColumn<>("Fine Amount");
        fineCol.setCellValueFactory(new PropertyValueFactory<>("fineAmount"));
        fineCol.setMaxWidth(140);

        table.getColumns().addAll(issueIdCol, bookIdCol, memberIdCol, dueDateCol, fineCol);

        Button refreshBtn = new Button("Refresh");
        refreshBtn.getStyleClass().add("secondary-btn");
        refreshBtn.setOnAction(e -> refreshOverdue());

        HBox top = new HBox(refreshBtn);
        top.setAlignment(Pos.CENTER_LEFT);
        top.setPadding(new Insets(10));
        top.getStyleClass().add("card");

        VBox layout = new VBox(10, top, table);
        layout.setPadding(new Insets(12));
        VBox.setVgrow(table, Priority.ALWAYS);

        tab.setContent(layout);

        tab.setOnSelectionChanged(e -> {
            if (tab.isSelected()) refreshOverdue();
        });

        return tab;
    }

    private Tab createAnalyticsTab() {
        Tab tab = new Tab("📊 Analytics");

        CategoryAxis x = new CategoryAxis();
        NumberAxis y = new NumberAxis();
        y.setLabel("Times Issued");
        x.setLabel("Category");

        BarChart<String, Number> chart = new BarChart<>(x, y);
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        chart.getStyleClass().add("card");

        Button loadBtn = new Button("Load Analytics");
        loadBtn.getStyleClass().add("primary-btn");

        loadBtn.setOnAction(e -> {
            try {
                Map<String, Integer> data = dao.getCategoryAnalytics();
                XYChart.Series<String, Number> s = new XYChart.Series<>();
                data.forEach((cat, count) -> s.getData().add(new XYChart.Data<>(cat == null ? "(Uncategorized)" : cat, count)));
                chart.getData().setAll(s);
            } catch (SQLException ex) {
                showDbError("Analytics load failed", ex);
            }
        });

        VBox layout = new VBox(10, new HBox(loadBtn), chart);
        layout.setPadding(new Insets(12));
        VBox.setVgrow(chart, Priority.ALWAYS);
        tab.setContent(layout);

        tab.setOnSelectionChanged(e -> {
            if (tab.isSelected() && chart.getData().isEmpty()) {
                loadBtn.fire();
            }
        });

        return tab;
    }

    private void refreshBooks() {
        try {
            booksData.setAll(dao.getAllAvailableBooks());
        } catch (SQLException ex) {
            showDbError("Failed to load books", ex);
        }
    }

    private void refreshMembers() {
        try {
            membersData.setAll(dao.getAllMembers());
        } catch (SQLException ex) {
            showDbError("Failed to load members", ex);
        }
    }

    private void refreshOverdue() {
        try {
            overdueData.setAll(dao.getOverdueTransactions());
        } catch (SQLException ex) {
            showDbError("Failed to load overdue transactions", ex);
        }
    }

    private static String req(TextField tf, String label) {
        String v = tf.getText();
        if (v == null || v.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        return v.trim();
    }

    private static void clear(TextField... fields) {
        for (TextField f : fields) f.clear();
    }

    private static Node labeled(String label, Control input) {
        VBox box = new VBox(6, new Label(label), input);
        box.setAlignment(Pos.CENTER_LEFT);
        VBox.setVgrow(input, Priority.NEVER);
        return box;
    }

    private static void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private static void showDbError(String context, Exception ex) {
        String msg = ex.getMessage() == null ? ex.getClass().getSimpleName() : ex.getMessage();
        showAlert(Alert.AlertType.ERROR, "Database Error", context + "\n\n" + msg);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
