package com.library;

import java.sql.*;

public class LoanDAO {

    // Kitap ödünç verme
    public static void borrowBook(int bookId, int memberId)
            throws SQLException {

        String findCopySql = """
                SELECT copy_id
                FROM BookCopies
                WHERE book_id = ?
                AND status = 'Available'
                ORDER BY copy_id
                LIMIT 1
                FOR UPDATE
                """;

        String insertLoanSql = """
                INSERT INTO Loans (copy_id, member_id, due_date)
                VALUES (?, ?, CURRENT_DATE + 14)
                """;

        String updateCopySql = """
                UPDATE BookCopies
                SET status = 'Borrowed'
                WHERE copy_id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                int copyId;

                // Uygun kitap kopyasını bul
                try (PreparedStatement statement =
                             connection.prepareStatement(findCopySql)) {

                    statement.setInt(1, bookId);

                    ResultSet rs = statement.executeQuery();

                    if (!rs.next()) {
                        System.out.println("Uygun kitap kopyası bulunamadı.");
                        connection.rollback();
                        return;
                    }

                    copyId = rs.getInt("copy_id");
                }

                // Ödünç kaydı oluştur
                try (PreparedStatement statement =
                             connection.prepareStatement(insertLoanSql)) {

                    statement.setInt(1, copyId);
                    statement.setInt(2, memberId);
                    statement.executeUpdate();
                }

                // Kitap durumunu güncelle
                try (PreparedStatement statement =
                             connection.prepareStatement(updateCopySql)) {

                    statement.setInt(1, copyId);
                    statement.executeUpdate();
                }

                connection.commit();

                System.out.println("Kitap başarıyla ödünç verildi!");
                System.out.println("Kitap kopya ID: " + copyId);
                System.out.println("Ödünç süresi: 14 gün");

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    // Kitap iade etme
    public static void returnBook(int loanId) throws SQLException {

        String findLoanSql = """
                SELECT copy_id
                FROM Loans
                WHERE loan_id = ?
                AND return_date IS NULL
                FOR UPDATE
                """;

        String returnSql = """
                UPDATE Loans
                SET return_date = CURRENT_DATE
                WHERE loan_id = ?
                """;

        String updateCopySql = """
                UPDATE BookCopies
                SET status = 'Available'
                WHERE copy_id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                int copyId;

                try (PreparedStatement statement =
                             connection.prepareStatement(findLoanSql)) {

                    statement.setInt(1, loanId);

                    ResultSet rs = statement.executeQuery();

                    if (!rs.next()) {
                        System.out.println(
                                "Aktif ödünç kaydı bulunamadı."
                        );
                        connection.rollback();
                        return;
                    }

                    copyId = rs.getInt("copy_id");
                }

                try (PreparedStatement statement =
                             connection.prepareStatement(returnSql)) {

                    statement.setInt(1, loanId);
                    statement.executeUpdate();
                }

                try (PreparedStatement statement =
                             connection.prepareStatement(updateCopySql)) {

                    statement.setInt(1, copyId);
                    statement.executeUpdate();
                }

                connection.commit();

                System.out.println("Kitap başarıyla iade edildi!");

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    // Aktif ödünç kayıtlarını listele
    public static void listActiveLoans() throws SQLException {

        String sql = """
                SELECT l.loan_id,
                       m.first_name,
                       m.last_name,
                       b.title,
                       l.loan_date,
                       l.due_date
                FROM Loans l
                JOIN Members m ON l.member_id = m.member_id
                JOIN BookCopies bc ON l.copy_id = bc.copy_id
                JOIN Books b ON bc.book_id = b.book_id
                WHERE l.return_date IS NULL
                ORDER BY l.due_date
                """;

        try (
            Connection connection = DatabaseConnection.getConnection();
            Statement statement = connection.createStatement();
            ResultSet rs = statement.executeQuery(sql)
        ) {

            System.out.println("\n--- AKTİF ÖDÜNÇ KAYITLARI ---");

            while (rs.next()) {
                System.out.println("----------------------------");
                System.out.println("Ödünç ID: " + rs.getInt("loan_id"));
                System.out.println(
                        "Üye: " + rs.getString("first_name")
                        + " " + rs.getString("last_name")
                );
                System.out.println("Kitap: " + rs.getString("title"));
                System.out.println("Alış tarihi: " + rs.getDate("loan_date"));
                System.out.println("Son iade tarihi: " + rs.getDate("due_date"));
            }
        }
    }

    // Geciken kitapları listele
    public static void listOverdueLoans() throws SQLException {

        String sql = """
                SELECT l.loan_id,
                       m.first_name,
                       m.last_name,
                       b.title,
                       l.due_date,
                       CURRENT_DATE - l.due_date AS overdue_days
                FROM Loans l
                JOIN Members m ON l.member_id = m.member_id
                JOIN BookCopies bc ON l.copy_id = bc.copy_id
                JOIN Books b ON bc.book_id = b.book_id
                WHERE l.return_date IS NULL
                AND l.due_date < CURRENT_DATE
                ORDER BY l.due_date
                """;

        try (
            Connection connection = DatabaseConnection.getConnection();
            Statement statement = connection.createStatement();
            ResultSet rs = statement.executeQuery(sql)
        ) {

            System.out.println("\n--- GECİKEN KİTAPLAR ---");

            while (rs.next()) {
                System.out.println("----------------------------");
                System.out.println("Ödünç ID: " + rs.getInt("loan_id"));
                System.out.println(
                        "Üye: " + rs.getString("first_name")
                        + " " + rs.getString("last_name")
                );
                System.out.println("Kitap: " + rs.getString("title"));
                System.out.println("Son iade tarihi: " + rs.getDate("due_date"));
                System.out.println(
                        "Gecikme günü: " + rs.getInt("overdue_days")
                );
            }
        }
    }

    // Tüm ödünç ve iade geçmişini listele
public static void listLoanHistory() throws SQLException {

    String sql = """
            SELECT l.loan_id,
                   m.first_name,
                   m.last_name,
                   b.title,
                   l.loan_date,
                   l.due_date,
                   l.return_date
            FROM Loans l
            JOIN Members m ON l.member_id = m.member_id
            JOIN BookCopies bc ON l.copy_id = bc.copy_id
            JOIN Books b ON bc.book_id = b.book_id
            ORDER BY l.loan_id DESC
            """;

    try (
        Connection connection = DatabaseConnection.getConnection();
        Statement statement = connection.createStatement();
        ResultSet rs = statement.executeQuery(sql)
    ) {

        System.out.println("\n--- ÖDÜNÇ VE İADE GEÇMİŞİ ---");

        boolean found = false;

        while (rs.next()) {

            found = true;

            System.out.println("----------------------------");
            System.out.println("Ödünç ID: " + rs.getInt("loan_id"));

            System.out.println(
                    "Üye: " + rs.getString("first_name")
                    + " " + rs.getString("last_name")
            );

            System.out.println("Kitap: " + rs.getString("title"));
            System.out.println("Alış tarihi: " + rs.getDate("loan_date"));
            System.out.println("Son iade tarihi: " + rs.getDate("due_date"));

            Date returnDate = rs.getDate("return_date");

            if (returnDate == null) {
                System.out.println("Durum: Henüz iade edilmedi");
            } else {
                System.out.println("İade tarihi: " + returnDate);
                System.out.println("Durum: İade edildi");
            }
        }

        if (!found) {
            System.out.println("Henüz ödünç geçmişi bulunmuyor.");
        }
    }
 }
}