package com.lms.controller;

import com.lms.dao.DatabaseHelper;
import com.lms.model.Book;
import com.lms.model.User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

@Controller
public class LibraryController {

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("books", loadBooks());
        model.addAttribute("users", loadUsers());
        return "index";
    }

    @PostMapping("/addBook")
    public String addBook(@RequestParam String title, @RequestParam String author, @RequestParam String isbn) {
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("INSERT INTO books (title, author, isbn) VALUES (?, ?, ?)")) {
            pstmt.setString(1, title);
            pstmt.setString(2, author);
            pstmt.setString(3, isbn);
            pstmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "redirect:/";
    }

    @PostMapping("/addUser")
    public String addUser(@RequestParam String name, @RequestParam String email) {
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement("INSERT INTO users (name, email) VALUES (?, ?)")) {
            pstmt.setString(1, name);
            pstmt.setString(2, email);
            pstmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "redirect:/";
    }

    @PostMapping("/issue")
    public String issueBook(@RequestParam int bookId, @RequestParam int userId) {
        try (Connection conn = DatabaseHelper.getConnection()) {
            PreparedStatement checkStmt = conn.prepareStatement("SELECT available FROM books WHERE id = ?");
            checkStmt.setInt(1, bookId);
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next() && rs.getInt("available") == 1) {
                // Issue
                PreparedStatement issueStmt = conn.prepareStatement("INSERT INTO lending (book_id, user_id, issue_date) VALUES (?, ?, CURRENT_DATE)");
                issueStmt.setInt(1, bookId);
                issueStmt.setInt(2, userId);
                issueStmt.executeUpdate();

                // Update book
                PreparedStatement updateStmt = conn.prepareStatement("UPDATE books SET available = 0 WHERE id = ?");
                updateStmt.setInt(1, bookId);
                updateStmt.executeUpdate();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "redirect:/";
    }

    @PostMapping("/return")
    public String returnBook(@RequestParam int bookId, org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttrs) {
        try (Connection conn = DatabaseHelper.getConnection()) {
            String getLendingSql = "SELECT issue_date, CAST((julianday('now') - julianday(issue_date)) AS INTEGER) as days_diff FROM lending WHERE book_id = ? AND return_date IS NULL";
            int lateFee = 0;
            try (PreparedStatement pStmt = conn.prepareStatement(getLendingSql)) {
                pStmt.setInt(1, bookId);
                ResultSet rs = pStmt.executeQuery();
                if (rs.next()) {
                    int daysBorrowed = rs.getInt("days_diff");
                    if (daysBorrowed > 14) {
                        lateFee = (daysBorrowed - 14) * 1;
                    }
                }
            }

            PreparedStatement lendingStmt = conn.prepareStatement("UPDATE lending SET return_date = CURRENT_DATE WHERE book_id = ? AND return_date IS NULL");
            lendingStmt.setInt(1, bookId);
            int updated = lendingStmt.executeUpdate();

            if (updated > 0) {
                PreparedStatement updateStmt = conn.prepareStatement("UPDATE books SET available = 1 WHERE id = ?");
                updateStmt.setInt(1, bookId);
                updateStmt.executeUpdate();
            }
            if (lateFee > 0) {
                redirectAttrs.addFlashAttribute("message", "Book returned. Late fee is $" + lateFee);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "redirect:/";
    }

    private List<Book> loadBooks() {
        List<Book> books = new ArrayList<>();
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM books")) {
            while (rs.next()) {
                books.add(new Book(rs.getInt("id"), rs.getString("title"), rs.getString("author"), rs.getString("isbn"), rs.getInt("available") == 1));
            }
        } catch (Exception e) {}
        return books;
    }

    private List<User> loadUsers() {
        List<User> users = new ArrayList<>();
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM users")) {
            while (rs.next()) {
                users.add(new User(rs.getInt("id"), rs.getString("name"), rs.getString("email")));
            }
        } catch (Exception e) {}
        return users;
    }
}
