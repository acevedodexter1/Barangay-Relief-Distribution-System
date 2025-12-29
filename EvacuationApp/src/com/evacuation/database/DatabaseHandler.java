package com.evacuation.database;

import java.sql.*;
import javax.swing.table.DefaultTableModel;

public class DatabaseHandler {
    
    private final String DB_URL = "jdbc:sqlite:evacuation_db.sqlite";
    private Connection conn;

    public DatabaseHandler() {
        connect();
        createTables();
    }

    private void connect() {
        try { conn = DriverManager.getConnection(DB_URL); } 
        catch (SQLException e) { System.out.println("DB Error: " + e.getMessage()); }
    }

    private void createTables() {
        try (Statement stmt = conn.createStatement()) {
            // Users Table
            stmt.execute("CREATE TABLE IF NOT EXISTS users (username TEXT PRIMARY KEY, password TEXT, role TEXT)");
            
            // Evacuees Table (With relief_status)
            stmt.execute("CREATE TABLE IF NOT EXISTS evacuees (" +
                         "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                         "username TEXT, fullname TEXT, address TEXT, members INTEGER, " +
                         "status TEXT, relief_status TEXT DEFAULT 'Pending', timestamp TEXT)");
            
            // Announcements Table
            stmt.execute("CREATE TABLE IF NOT EXISTS announcements (id INTEGER PRIMARY KEY, message TEXT, timestamp TEXT)");

            // Audit Logs Table
            stmt.execute("CREATE TABLE IF NOT EXISTS audit_logs (" +
                         "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                         "user TEXT, action TEXT, details TEXT, timestamp TEXT)");

            // Create Admin Account if not exists
            ResultSet rs = stmt.executeQuery("SELECT * FROM users WHERE username='admin'");
            if (!rs.next()) {
                stmt.execute("INSERT INTO users (username, password, role) VALUES ('admin', 'admin123', 'admin')");
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // --- LOGGING SYSTEM ---
    public void addLog(String user, String action, String details) {
        try (PreparedStatement pst = conn.prepareStatement("INSERT INTO audit_logs (user, action, details, timestamp) VALUES (?, ?, ?, datetime('now','localtime'))")) {
            pst.setString(1, user); pst.setString(2, action); pst.setString(3, details);
            pst.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public DefaultTableModel getLogs() {
        DefaultTableModel model = new DefaultTableModel(new String[]{"Time", "User", "Action", "Details"}, 0);
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery("SELECT * FROM audit_logs ORDER BY id DESC")) {
            while (rs.next()) {
                model.addRow(new Object[]{ rs.getString("timestamp"), rs.getString("user"), rs.getString("action"), rs.getString("details") });
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return model;
    }

    // --- ANNOUNCEMENTS ---
    public void postAnnouncement(String msg) {
        try (PreparedStatement pst = conn.prepareStatement("INSERT INTO announcements (message, timestamp) VALUES (?, datetime('now','localtime'))")) {
            pst.setString(1, msg); pst.executeUpdate();
            addLog("ADMIN", "ANNOUNCEMENT", "Posted: " + msg);
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public String getLatestAnnouncement() {
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery("SELECT message FROM announcements ORDER BY id DESC LIMIT 1")) {
            if (rs.next()) return rs.getString("message");
        } catch (SQLException e) { }
        return "No announcements yet.";
    }

    // --- RELIEF GOODS ---
    public void markReliefReceived(String id) {
        try (PreparedStatement pst = conn.prepareStatement("UPDATE evacuees SET relief_status='Received' WHERE id=?")) {
            pst.setString(1, id); pst.executeUpdate();
            addLog("ADMIN", "DISTRIBUTION", "Gave relief to ID: " + id);
        } catch (SQLException e) { e.printStackTrace(); }
    }

    // --- EVACUEE MANAGEMENT ---
    public boolean addEvacuee(String u, String n, String a, int m, String s) {
        String sql = "INSERT INTO evacuees (username, fullname, address, members, status, relief_status, timestamp) VALUES (?, ?, ?, ?, ?, 'Pending', datetime('now', 'localtime'))";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, u); pst.setString(2, n); pst.setString(3, a); pst.setInt(4, m); pst.setString(5, s);
            pst.executeUpdate();
            String actor = u.equals("WALK-IN") ? "ADMIN" : u;
            addLog(actor, "REGISTER", "Added Family: " + n);
            return true;
        } catch (SQLException e) { return false; }
    }

    public void deleteEvacuee(String id) {
        try (PreparedStatement pst = conn.prepareStatement("DELETE FROM evacuees WHERE id=?")) {
            pst.setString(1, id); pst.executeUpdate();
            addLog("ADMIN", "DELETE", "Removed Record ID: " + id);
        } catch (SQLException e) { }
    }

 // --- UPDATED SEARCH WITH ALPHABETICAL ORDER ---
    public DefaultTableModel searchEvacuees(String keyword) {
        // Headers ng Table
        DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Name", "Address", "Members", "Vuln. Status", "Relief Status", "Time"}, 0
        );
        
        // DITO TAYO NAG-CHANGE: Nagdagdag ng "ORDER BY fullname ASC"
        String sql = "SELECT * FROM evacuees WHERE fullname LIKE ? OR address LIKE ? ORDER BY fullname ASC";
        
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, "%" + keyword + "%"); 
            pst.setString(2, "%" + keyword + "%");
            
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("id"), 
                    rs.getString("fullname"), 
                    rs.getString("address"),
                    rs.getInt("members"), 
                    rs.getString("status"), 
                    rs.getString("relief_status"), 
                    rs.getString("timestamp")
                });
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return model;
    }
    
    public DefaultTableModel getEvacueeTableData() { return searchEvacuees(""); }

    public int[] getStats() { // [Total, Vulnerable, Received]
        int t=0, v=0, r=0;
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery("SELECT status, relief_status FROM evacuees")) {
            while(rs.next()){
                t++;
                if(!rs.getString("status").equals("None")) v++;
                if(rs.getString("relief_status").equals("Received")) r++;
            }
        } catch(SQLException e) { }
        return new int[]{t, v, r};
    }

    // Login & User Reg
    public String checkLogin(String u, String p) {
        try (PreparedStatement pst = conn.prepareStatement("SELECT role FROM users WHERE username=? AND password=?")) {
            pst.setString(1, u); pst.setString(2, p);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                addLog(u, "LOGIN", "User logged in");
                return rs.getString("role");
            }
        } catch (SQLException e) { } return null; 
    }

    public boolean registerUser(String u, String p) {
        try (PreparedStatement pst = conn.prepareStatement("INSERT INTO users VALUES (?, ?, 'user')")) {
            pst.setString(1, u); pst.setString(2, p); pst.executeUpdate();
            addLog(u, "ACCOUNT", "New Account Created");
            return true;
        } catch (SQLException e) { return false; } 
    }
 // Method para kunin ang role ng user
    public String getUserRole(String username, String password) {
        String role = null;
        try {
            // I-adjust mo ang 'users', 'username', 'password', 'role' base sa database mo
            String query = "SELECT role FROM users WHERE username = ? AND password = ?";
            PreparedStatement pst = conn.prepareStatement(query);
            pst.setString(1, username);
            pst.setString(2, password);
            
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                role = rs.getString("role"); // Kukunin niya kung "admin" o "user"
            }
            rs.close();
            pst.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return role; // Ibabalik nito ang role (Example: "admin" or "user")
    }
 // --- DAGDAG PARA SA USER EDIT & VIEW ---

    // 1. Kunin ang detalye ng user (Para sa "Certificate" view)
 // Siguraduhing ito ang gamit mo sa DatabaseHandler.java
    public String[] getEvacueeDetails(String username) {
        // Tandaan: Nagdagdag tayo ng "relief_status" sa dulo
        String query = "SELECT fullname, address, members, status, relief_status FROM evacuees WHERE username = ?";
        try (PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setString(1, username);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                // Dapat 5 items ang ibabalik nito:
                return new String[]{
                    rs.getString("fullname"),      // Index 0
                    rs.getString("address"),       // Index 1
                    String.valueOf(rs.getInt("members")), // Index 2
                    rs.getString("status"),        // Index 3
                    rs.getString("relief_status")  // Index 4 (Ito yung hinahanap ng UserPanel)
                };
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null; 
    }
    // 2. I-update ang detalye (Kapag nag-edit si user)
    public boolean updateEvacuee(String u, String n, String a, int m, String s) {
        String sql = "UPDATE evacuees SET fullname=?, address=?, members=?, status=? WHERE username=?";
        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, n); 
            pst.setString(2, a); 
            pst.setInt(3, m); 
            pst.setString(4, s);
            pst.setString(5, u); // Where username = ?
            pst.executeUpdate();
            addLog(u, "UPDATE", "Updated Family Info");
            return true;
        } catch (SQLException e) { return false; }
    }
}