package com.example.chezmopi.utils;

import java.sql.*;
import java.util.List;

/**
 * UTIL — All database operations.
 * Connects to MySQL, sets up tables, validates login, saves orders.
 */
public class DatabaseManager {

    private static final String HOST = "jdbc:mysql://localhost:3306/";
    private static final String DB   = "chezmopi";
    private static final String URL  = HOST + DB + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASS = "MALEFU";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public static void setup() {
        try {
            Connection conn = DriverManager.getConnection(
                HOST + "?useSSL=false&serverTimezone=UTC", USER, PASS);
            Statement st = conn.createStatement();

            st.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB);
            st.executeUpdate("USE " + DB);

            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS users (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "username VARCHAR(50) NOT NULL UNIQUE," +
                "password VARCHAR(100) NOT NULL," +
                "full_name VARCHAR(100)," +
                "role VARCHAR(20) DEFAULT 'staff'," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

            ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM users WHERE username='admin'");
            rs.next();
            if (rs.getInt(1) == 0) {
                st.executeUpdate(
                    "INSERT INTO users (username,password,full_name,role)" +
                    " VALUES ('admin','mopi2025','MOPI Administrator','admin')");
            }

            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS orders (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "order_ref VARCHAR(30) NOT NULL," +
                "cashier VARCHAR(50)," +
                "total_amount DECIMAL(10,2) NOT NULL," +
                "amount_tendered DECIMAL(10,2) NOT NULL," +
                "change_given DECIMAL(10,2) NOT NULL," +
                "points_earned INT DEFAULT 0," +
                "order_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS order_items (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "order_ref VARCHAR(30) NOT NULL," +
                "category VARCHAR(20) NOT NULL," +
                "item_name VARCHAR(100) NOT NULL," +
                "price DECIMAL(10,2) NOT NULL)");

            st.executeUpdate(
                "CREATE TABLE IF NOT EXISTS loyalty (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "username VARCHAR(50) NOT NULL UNIQUE," +
                "total_points INT DEFAULT 0," +
                "total_spent DECIMAL(10,2) DEFAULT 0.00," +
                "last_visit TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)");

            rs = st.executeQuery("SELECT COUNT(*) FROM loyalty WHERE username='admin'");
            rs.next();
            if (rs.getInt(1) == 0) {
                st.executeUpdate(
                    "INSERT INTO loyalty (username,total_points,total_spent) VALUES ('admin',0,0.00)");
            }

            st.close(); conn.close();
            System.out.println("[ChezMopi] Database ready.");

        } catch (SQLException e) {
            System.err.println("[ChezMopi] DB setup error: " + e.getMessage());
        }
    }

    public static boolean validateLogin(String username, String password) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT id FROM users WHERE username=? AND password=?")) {
            ps.setString(1, username);
            ps.setString(2, password);
            return ps.executeQuery().next();
        } catch (SQLException e) {
            System.err.println("[ChezMopi] Login error: " + e.getMessage());
            return false;
        }
    }

    public static String registerUser(String username, String password,
                                       String fullName, String role) {
        try (Connection conn = getConnection()) {
            PreparedStatement check = conn.prepareStatement(
                "SELECT COUNT(*) FROM users WHERE username=?");
            check.setString(1, username);
            ResultSet rs = check.executeQuery();
            rs.next();
            if (rs.getInt(1) > 0) return "EXISTS";

            PreparedStatement ins = conn.prepareStatement(
                "INSERT INTO users (username,password,full_name,role) VALUES (?,?,?,?)");
            ins.setString(1, username); ins.setString(2, password);
            ins.setString(3, fullName); ins.setString(4, role);
            ins.executeUpdate();

            PreparedStatement loy = conn.prepareStatement(
                "INSERT INTO loyalty (username,total_points,total_spent) VALUES (?,0,0.00)");
            loy.setString(1, username);
            loy.executeUpdate();

            return "SUCCESS";
        } catch (SQLException e) {
            return e.getMessage();
        }
    }

    public static String getFullName(String username) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT full_name FROM users WHERE username=?")) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("full_name");
        } catch (SQLException e) {
            System.err.println("[ChezMopi] getFullName error: " + e.getMessage());
        }
        return username;
    }

    public static int getLoyaltyPoints(String username) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT total_points FROM loyalty WHERE username=?")) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("total_points");
        } catch (SQLException e) {
            System.err.println("[ChezMopi] getLoyalty error: " + e.getMessage());
        }
        return 0;
    }

    public static void saveOrder(String ref, String cashier,
                                  double total, double paid, double change,
                                  int points, List<String[]> items) {
        try (Connection conn = getConnection()) {
            PreparedStatement o = conn.prepareStatement(
                "INSERT INTO orders (order_ref,cashier,total_amount," +
                "amount_tendered,change_given,points_earned) VALUES (?,?,?,?,?,?)");
            o.setString(1, ref); o.setString(2, cashier);
            o.setDouble(3, total); o.setDouble(4, paid);
            o.setDouble(5, change); o.setInt(6, points);
            o.executeUpdate();

            PreparedStatement i = conn.prepareStatement(
                "INSERT INTO order_items (order_ref,category,item_name,price) VALUES (?,?,?,?)");
            for (String[] item : items) {
                i.setString(1, ref); i.setString(2, item[0]);
                i.setString(3, item[1]); i.setDouble(4, Double.parseDouble(item[2]));
                i.addBatch();
            }
            i.executeBatch();

            PreparedStatement l = conn.prepareStatement(
                "INSERT INTO loyalty (username,total_points,total_spent)" +
                " VALUES (?,?,?) ON DUPLICATE KEY UPDATE" +
                " total_points=total_points+?, total_spent=total_spent+?");
            l.setString(1, cashier); l.setInt(2, points); l.setDouble(3, total);
            l.setInt(4, points); l.setDouble(5, total);
            l.executeUpdate();

        } catch (SQLException e) {
            System.err.println("[ChezMopi] saveOrder error: " + e.getMessage());
        }
    }
}
