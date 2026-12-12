package com.library;

import java.sql.*;

public class MemberDAO {

    // Üyeleri listele
    public static void listMembers() throws SQLException {

        String sql = "SELECT * FROM Members ORDER BY member_id";

        try (
            Connection connection = DatabaseConnection.getConnection();
            Statement statement = connection.createStatement();
            ResultSet rs = statement.executeQuery(sql)
        ) {

            System.out.println("\n--- KÜTÜPHANE ÜYELERİ ---");

            while (rs.next()) {

                System.out.println("----------------------------");
                System.out.println("ID: " + rs.getInt("member_id"));
                System.out.println("Ad: " + rs.getString("first_name"));
                System.out.println("Soyad: " + rs.getString("last_name"));
                System.out.println("E-posta: " + rs.getString("email"));
                System.out.println("Telefon: " + rs.getString("phone"));
                System.out.println("Kayıt tarihi: " + rs.getDate("registration_date"));
            }
        }
    }

    // Üye ekle
    public static void addMember(
            String firstName,
            String lastName,
            String email,
            String phone
    ) throws SQLException {

        String sql = """
                INSERT INTO Members (first_name, last_name, email, phone)
                VALUES (?, ?, ?, ?)
                """;

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(1, firstName);
            statement.setString(2, lastName);
            statement.setString(3, email);
            statement.setString(4, phone);

            statement.executeUpdate();

            System.out.println("Üye başarıyla eklendi!");
        }
    }

    // Üye sil
    public static void deleteMember(int memberId) throws SQLException {

        String sql = "DELETE FROM Members WHERE member_id = ?";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, memberId);

            int result = statement.executeUpdate();

            if (result > 0) {
                System.out.println("Üye başarıyla silindi!");
            } else {
                System.out.println("Üye bulunamadı.");
            }
        }
    }

    public static void updateMember(
        int memberId,
        String firstName,
        String lastName,
        String email,
        String phone
) throws SQLException {

    String sql = """
            UPDATE Members
            SET first_name = ?,
                last_name = ?,
                email = ?,
                phone = ?
            WHERE member_id = ?
            """;

    try (
        Connection connection = DatabaseConnection.getConnection();
        PreparedStatement statement = connection.prepareStatement(sql)
    ) {

        statement.setString(1, firstName);
        statement.setString(2, lastName);
        statement.setString(3, email);
        statement.setString(4, phone);
        statement.setInt(5, memberId);

        int result = statement.executeUpdate();

        if (result > 0) {
            System.out.println("Üye başarıyla güncellendi!");
        } else {
            System.out.println("Üye bulunamadı.");
        }
    }
 }
}