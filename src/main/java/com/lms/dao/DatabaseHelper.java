package com.lms.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class DatabaseHelper {

    private static final String DB_URL = "jdbc:sqlite:lms.db";

    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(DB_URL);
    }

    public static void initializeDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Create Books Table
            String createBooksTable = "CREATE TABLE IF NOT EXISTS books ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "title TEXT NOT NULL,"
                    + "author TEXT NOT NULL,"
                    + "isbn TEXT UNIQUE NOT NULL,"
                    + "available INTEGER DEFAULT 1"
                    + ")";
            stmt.execute(createBooksTable);

            // Create Users Table
            String createUsersTable = "CREATE TABLE IF NOT EXISTS users ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "name TEXT NOT NULL,"
                    + "email TEXT UNIQUE NOT NULL"
                    + ")";
            stmt.execute(createUsersTable);

            // Create Lending Table
            String createLendingTable = "CREATE TABLE IF NOT EXISTS lending ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "book_id INTEGER,"
                    + "user_id INTEGER,"
                    + "issue_date DATE DEFAULT CURRENT_DATE,"
                    + "return_date DATE,"
                    + "FOREIGN KEY(book_id) REFERENCES books(id),"
                    + "FOREIGN KEY(user_id) REFERENCES users(id)"
                    + ")";
            stmt.execute(createLendingTable);

            System.out.println("Database initialized successfully.");
        } catch (Exception e) {
            System.err.println("Database initialization failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
