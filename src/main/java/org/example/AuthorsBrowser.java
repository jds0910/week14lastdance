package org.example;

import java.sql.*;
import java.util.Scanner;

public class AuthorsBrowser {

    public static void main(String[] args) {

        String sqlAll = "SELECT * FROM Authors";

        try (Connection c = DatabaseUtil.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sqlAll)) {

            System.out.println("All authors:");

            while (rs.next()) {
                System.out.println(
                        "ID: " + rs.getInt("AuthorID") + " | " +
                                rs.getString("FirstName") + " " +
                                rs.getString("LastName")
                );
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }

        Scanner scanner = new Scanner(System.in);
        System.out.print("\nEnter last-name prefix to search: ");
        String prefix = scanner.nextLine();

        String sqlSearch = "SELECT * FROM Authors WHERE LastName LIKE ?";

        try (Connection c = DatabaseUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sqlSearch)) {

            ps.setString(1, prefix + "%");

            ResultSet rs = ps.executeQuery();

            boolean found = false;

            while (rs.next()) {
                found = true;
                System.out.println(
                        "ID: " + rs.getInt("AuthorID") + " | " +
                                rs.getString("FirstName") + " " +
                                rs.getString("LastName")
                );
            }

            if (!found) {
                System.out.println("No results found.");
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }

        scanner.close();
    }
}