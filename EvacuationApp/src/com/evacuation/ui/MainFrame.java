package com.evacuation.ui;


import com.evacuation.database.DatabaseHandler;
import com.evacuation.ui.panels.AdminPanel;
import com.evacuation.ui.panels.UserPanels;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private DatabaseHandler dbHandler;
    private String currentUser; 

    public MainFrame() {
        dbHandler = new DatabaseHandler(); // Initialize Database
        
        setTitle("Barangay Relief Distribution  Management System");
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Instantiate Panels (Passing 'this' MainFrame to them)
        mainPanel.add(new UserPanels.LoginPanel(this), "LOGIN");
        mainPanel.add(new UserPanels.RegisterPanel(this), "REGISTER");
        mainPanel.add(new UserPanels.EvacueeFormPanel(this), "USER_DASH");
        mainPanel.add(new AdminPanel(this), "ADMIN_DASH");

        add(mainPanel);
    }

    // Methods accessible by other packages
    public void switchPanel(String panelName) {
        cardLayout.show(mainPanel, panelName);
    }

    public DatabaseHandler getDb() { return dbHandler; }
    
    public void setCurrentUser(String user) { this.currentUser = user; }
    public String getCurrentUser() { return currentUser; }
}