package dao;

import model.Book;
import model.IssueTransaction;
import model.Member;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class LibraryDAO {
    private final DBConnectionProvider db;

    public interface DBConnectionProvider {
        Connection getConnection() throws SQLException;
    }

    public LibraryDAO(DBConnectionProvider db) {
        this.db = db;
    }

    public List<Book> getAllAvailableBooks() throws SQLException {
        String sql = """
                SELECT book_id, title, author, category, available_copies
                FROM Book
                WHERE available_copies > 0
                ORDER BY book_id
                """;
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Book> out = new ArrayList<>();
            while (rs.next()) {
                out.add(new Book(
                        rs.getInt("book_id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getString("category"),
                        rs.getInt("available_copies")
                ));
            }
            return out;
        }
    }

    public List<Book> searchBooksByTitle(String keyword) throws SQLException {
        String sql = """
                SELECT book_id, title, author, category, available_copies
                FROM Book
                WHERE available_copies > 0
                  AND LOWER(title) LIKE '%' || LOWER(?) || '%'
                ORDER BY book_id
                """;
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, keyword);
            try (ResultSet rs = ps.executeQuery()) {
                List<Book> out = new ArrayList<>();
                while (rs.next()) {
                    out.add(new Book(
                            rs.getInt("book_id"),
                            rs.getString("title"),
                            rs.getString("author"),
                            rs.getString("category"),
                            rs.getInt("available_copies")
                    ));
                }
                return out;
            }
        }
    }

    public List<Book> searchBooksByAuthor(String keyword) throws SQLException {
        String sql = """
                SELECT book_id, title, author, category, available_copies
                FROM Book
                WHERE available_copies > 0
                  AND LOWER(author) LIKE '%' || LOWER(?) || '%'
                ORDER BY book_id
                """;
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, keyword);
            try (ResultSet rs = ps.executeQuery()) {
                List<Book> out = new ArrayList<>();
                while (rs.next()) {
                    out.add(new Book(
                            rs.getInt("book_id"),
                            rs.getString("title"),
                            rs.getString("author"),
                            rs.getString("category"),
                            rs.getInt("available_copies")
                    ));
                }
                return out;
            }
        }
    }

    public void addBook(String title, String author, String publisher, String category, int copies) throws SQLException {
        String sql = """
                INSERT INTO Book (book_id, title, author, publisher, category, total_copies, available_copies)
                VALUES (seq_book.NEXTVAL, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.setString(2, author);
            ps.setString(3, publisher);
            ps.setString(4, category);
            ps.setInt(5, copies);
            ps.setInt(6, copies);
            ps.executeUpdate();
        }
    }

    public List<Member> getAllMembers() throws SQLException {
        String sql = """
                SELECT member_id, name, email, phone, status
                FROM Member
                ORDER BY member_id
                """;
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Member> out = new ArrayList<>();
            while (rs.next()) {
                out.add(new Member(
                        rs.getInt("member_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("status")
                ));
            }
            return out;
        }
    }

    public void registerMember(String name, String email, String phone) throws SQLException {
        String sql = """
                INSERT INTO Member (member_id, name, email, phone, membership_date, status)
                VALUES (seq_member.NEXTVAL, ?, ?, ?, SYSDATE, 'active')
                """;
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.executeUpdate();
        }
    }

    public void issueBook(int bookId, int memberId, int adminId, int days) throws SQLException {
        String call = "{call sp_issue_book(?,?,?,?)}";
        try (Connection c = db.getConnection();
             CallableStatement cs = c.prepareCall(call)) {
            cs.setInt(1, bookId);
            cs.setInt(2, memberId);
            cs.setInt(3, adminId);
            cs.setInt(4, days);
            cs.execute();
        }
    }

    public void returnBook(int issueId) throws SQLException {
        String call = "{call sp_return_book(?)}";
        try (Connection c = db.getConnection();
             CallableStatement cs = c.prepareCall(call)) {
            cs.setInt(1, issueId);
            cs.execute();
        }
    }

    public List<IssueTransaction> getOverdueTransactions() throws SQLException {
        String sql = """
                SELECT issue_id, book_id, member_id, due_date, fine_amount, status
                FROM Issue_Transaction
                WHERE status = 'overdue'
                ORDER BY due_date
                """;
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<IssueTransaction> out = new ArrayList<>();
            while (rs.next()) {
                Date due = rs.getDate("due_date");
                LocalDate dueLocal = due == null ? null : due.toLocalDate();
                BigDecimal fine = rs.getBigDecimal("fine_amount");
                out.add(new IssueTransaction(
                        rs.getInt("issue_id"),
                        rs.getInt("book_id"),
                        rs.getInt("member_id"),
                        dueLocal,
                        fine,
                        rs.getString("status")
                ));
            }
            return out;
        }
    }

    public void markAllOverdue() throws SQLException {
        String call = "{call sp_mark_overdue()}";
        try (Connection c = db.getConnection();
             CallableStatement cs = c.prepareCall(call)) {
            cs.execute();
        }
    }

    public Map<String, Integer> getCategoryAnalytics() throws SQLException {
        String sql = """
                SELECT b.category AS category, COUNT(*) AS times_issued
                FROM Issue_Transaction it
                JOIN Book b ON b.book_id = it.book_id
                GROUP BY b.category
                ORDER BY COUNT(*) DESC
                """;
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            Map<String, Integer> out = new LinkedHashMap<>();
            while (rs.next()) {
                out.put(rs.getString("category"), rs.getInt("times_issued"));
            }
            return out;
        }
    }
}
