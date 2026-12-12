package com.library;

import java.sql.*;

public class BookDAO {

    public static void searchBook(String keyword) throws SQLException {

    String sql = """
            SELECT * FROM Books
            WHERE title ILIKE ? OR author ILIKE ?
            ORDER BY book_id
            """;

    try (
        Connection connection = DatabaseConnection.getConnection();
        PreparedStatement statement =
                connection.prepareStatement(sql)
    ) {

        statement.setString(1, "%" + keyword + "%");
        statement.setString(2, "%" + keyword + "%");

        ResultSet rs = statement.executeQuery();

        boolean found = false;

        while (rs.next()) {

            found = true;

            System.out.println("--------------------");
            System.out.println("ID: " + rs.getInt("book_id"));
            System.out.println("Kitap: " + rs.getString("title"));
            System.out.println("Yazar: " + rs.getString("author"));
            System.out.println("ISBN: " + rs.getString("isbn"));
            System.out.println("Kategori: " + rs.getString("category"));
            System.out.println(
                    "Basım yılı: " + rs.getInt("publication_year")
            );
        }

        if (!found) {
            System.out.println("Kitap bulunamadı.");
        }
    }
}

    public static void updateBook(
        int bookId,
        String title,
        String author,
        String isbn,
        String category,
        int year
) throws SQLException {

    String sql = """
            UPDATE Books
            SET title = ?,
                author = ?,
                isbn = ?,
                category = ?,
                publication_year = ?
            WHERE book_id = ?
            """;

    try (
        Connection connection = DatabaseConnection.getConnection();
        PreparedStatement statement =
                connection.prepareStatement(sql)
    ) {

        statement.setString(1, title);
        statement.setString(2, author);
        statement.setString(3, isbn);
        statement.setString(4, category);
        statement.setInt(5, year);
        statement.setInt(6, bookId);

        int result = statement.executeUpdate();

        if (result > 0) {
            System.out.println("Kitap başarıyla güncellendi!");
        } else {
            System.out.println("Kitap bulunamadı.");
        }
    }
}

    public static void deleteBook(int bookId) throws SQLException {

    String checkSql = """
            SELECT COUNT(*)
            FROM Loans l
            JOIN BookCopies bc ON l.copy_id = bc.copy_id
            WHERE bc.book_id = ?
            """;

    String deleteCopiesSql =
            "DELETE FROM BookCopies WHERE book_id = ?";

    String deleteBookSql =
            "DELETE FROM Books WHERE book_id = ?";

    try (Connection connection = DatabaseConnection.getConnection()) {

        connection.setAutoCommit(false);

        try {
            // Kitabın ödünç geçmişi var mı?
            try (PreparedStatement check =
                         connection.prepareStatement(checkSql)) {

                check.setInt(1, bookId);

                ResultSet rs = check.executeQuery();
                rs.next();

                if (rs.getInt(1) > 0) {
                    connection.rollback();
                    System.out.println(
                            "Bu kitabın ödünç geçmişi var. Silinemez."
                    );
                    return;
                }
            }

            // Önce fiziksel kopyaları sil
            try (PreparedStatement copies =
                         connection.prepareStatement(deleteCopiesSql)) {

                copies.setInt(1, bookId);
                copies.executeUpdate();
            }

            // Ardından kitabı sil
            try (PreparedStatement book =
                         connection.prepareStatement(deleteBookSql)) {

                book.setInt(1, bookId);

                int affectedRows = book.executeUpdate();

                if (affectedRows > 0) {
                    connection.commit();
                    System.out.println("Kitap başarıyla silindi!");
                } else {
                    connection.rollback();
                    System.out.println("Kitap bulunamadı.");
                }
            }

        } catch (SQLException e) {
            connection.rollback();
            throw e;
        }
    }
}

    public static void addBook(
        String title,
        String author,
        String isbn,
        String category,
        int year
) throws SQLException {

    String sql = """
            INSERT INTO Books (title, author, isbn, category, publication_year)
            VALUES (?, ?, ?, ?, ?)
            """;

    try (
        Connection connection = DatabaseConnection.getConnection();
        java.sql.PreparedStatement statement =
                connection.prepareStatement(sql)
    ) {

        statement.setString(1, title);
        statement.setString(2, author);
        statement.setString(3, isbn);
        statement.setString(4, category);
        statement.setInt(5, year);

        statement.executeUpdate();

        System.out.println("Kitap başarıyla eklendi!");
    }
}

    public static void listBooks() throws SQLException {

        String sql = "SELECT * FROM Books ORDER BY book_id";

        try (
            Connection connection = DatabaseConnection.getConnection();
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(sql)
        ) {

            System.out.println("\n--- KÜTÜPHANEDEKİ KİTAPLAR ---");

            while (resultSet.next()) {

                int id = resultSet.getInt("book_id");
                String title = resultSet.getString("title");
                String author = resultSet.getString("author");
                String category = resultSet.getString("category");
                int year = resultSet.getInt("publication_year");

                System.out.println("----------------------------");
                System.out.println("ID: " + id);
                System.out.println("Kitap: " + title);
                System.out.println("Yazar: " + author);
                System.out.println("Kategori: " + category);
                System.out.println("Basım yılı: " + year);
            }
        }
    }
}