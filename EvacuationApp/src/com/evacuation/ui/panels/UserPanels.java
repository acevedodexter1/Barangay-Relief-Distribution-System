package com.evacuation.ui.panels;

import com.evacuation.ui.MainFrame;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;

public class UserPanels {

    // ==========================================
    // 1. LOGIN PANEL (FIXED NA ANG CONNECTION)
    // ==========================================
    public static class LoginPanel extends JPanel {
        public LoginPanel(MainFrame frame) {
            // -- UI SETUP (Design part) --
            setBackground(new Color(240, 242, 245)); 
            setLayout(new GridBagLayout());

            JPanel card = createCard(); 
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(0, 0, 10, 0);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.gridx = 0;

            // Logo / Icon
            gbc.gridy = 0; gbc.anchor = GridBagConstraints.CENTER;
            card.add(loadLogo("🏠"), gbc); 

            gbc.gridy = 1; gbc.insets = new Insets(0, 0, 30, 0);
            JLabel title = new JLabel("RELIEF GOODS TRACKING SYSTEM", SwingConstants.CENTER); 
            title.setFont(new Font("Segoe UI", Font.BOLD, 20)); 
            title.setForeground(new Color(33, 37, 41));
            card.add(title, gbc);

            // Inputs
            gbc.gridy = 2; gbc.insets = new Insets(0, 0, 5, 0); gbc.anchor = GridBagConstraints.WEST;
            card.add(createLabel("Username"), gbc);

            gbc.gridy = 3; gbc.insets = new Insets(0, 0, 15, 0);
            JTextField txtUser = createStyledField();
            card.add(txtUser, gbc);

            gbc.gridy = 4; gbc.insets = new Insets(0, 0, 5, 0);
            card.add(createLabel("Password"), gbc);

            gbc.gridy = 5; gbc.insets = new Insets(0, 0, 25, 0);
            JPasswordField txtPass = createStyledPasswordField();
            card.add(txtPass, gbc);

            // Button
            gbc.gridy = 6; gbc.insets = new Insets(0, 0, 15, 0);
            JButton btnLogin = new JButton("LOGIN");
            styleButton(btnLogin, new Color(0, 123, 255), new Color(0, 105, 217)); 
            card.add(btnLogin, gbc);

            // Register Link
            gbc.gridy = 7; gbc.anchor = GridBagConstraints.CENTER;
            JLabel lblReg = createLink("Create new account");
            card.add(lblReg, gbc);

            // -- FUNCTIONALITY PART (ITO ANG INAYOS KO) --
            
            // Pag click ng "Create new account" -> Punta sa Register
            lblReg.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) { frame.switchPanel("REGISTER"); }
            });
            
            // Pag click ng "LOGIN" -> Check sa Database
            btnLogin.addActionListener(e -> {
                String u = txtUser.getText().trim();
                String p = new String(txtPass.getPassword()).trim();
                
                if(u.isEmpty() || p.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please enter Username and Password.");
                    return;
                }

                // Check sa Database
                String role = frame.getDb().checkLogin(u, p);
                
                if(role != null) {
                    // SUCCESS!
                    JOptionPane.showMessageDialog(this, "Login Successful! Welcome " + role);

                    // --- DITO ANG FIX: Ginamit ko na ang pangalan galing sa MainFrame ---
                    if(role.equalsIgnoreCase("admin")) {
                        frame.switchPanel("ADMIN_DASH"); // Dati "ADMIN" lang
                    } else { 
                        frame.setCurrentUser(u); 
                        frame.switchPanel("USER_DASH");  // Dati "EVACUEE_FORM"
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid Username or Password", "Login Failed", JOptionPane.ERROR_MESSAGE);
                }
            });

            add(card);
        }
    }

    // ==========================================
    // 2. REGISTER PANEL (Walang binago, OK na ito)
    // ==========================================
    public static class RegisterPanel extends JPanel {
        public RegisterPanel(MainFrame frame) {
            setBackground(new Color(240, 242, 245));
            setLayout(new GridBagLayout());

            JPanel card = createCard();
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(0, 0, 10, 0);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.gridx = 0;

            gbc.gridy = 0; gbc.anchor = GridBagConstraints.CENTER;
            card.add(loadLogo("📝"), gbc);

            gbc.gridy = 1; gbc.insets = new Insets(0, 0, 30, 0);
            JLabel title = new JLabel("CREATE ACCOUNT", SwingConstants.CENTER); 
            title.setFont(new Font("Segoe UI", Font.BOLD, 22)); 
            title.setForeground(new Color(33, 37, 41));
            card.add(title, gbc);

            gbc.gridy = 2; gbc.insets = new Insets(0, 0, 5, 0); gbc.anchor = GridBagConstraints.WEST;
            card.add(createLabel("Choose Username"), gbc);

            gbc.gridy = 3; gbc.insets = new Insets(0, 0, 15, 0);
            JTextField txtUser = createStyledField();
            card.add(txtUser, gbc);

            gbc.gridy = 4; gbc.insets = new Insets(0, 0, 5, 0);
            card.add(createLabel("Password"), gbc);

            gbc.gridy = 5; gbc.insets = new Insets(0, 0, 25, 0);
            JPasswordField txtPass = createStyledPasswordField();
            card.add(txtPass, gbc);

            gbc.gridy = 6; gbc.insets = new Insets(0, 0, 15, 0);
            JButton btnReg = new JButton("REGISTER");
            styleButton(btnReg, new Color(0, 123, 255), new Color(0, 105, 217));
            card.add(btnReg, gbc);

            gbc.gridy = 7; gbc.anchor = GridBagConstraints.CENTER;
            JLabel lblBack = createLink("← Back to Login");
            lblBack.setForeground(Color.GRAY);
            card.add(lblBack, gbc);

            // -- FUNCTIONALITY PART --
            lblBack.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) { frame.switchPanel("LOGIN"); }
            });

            btnReg.addActionListener(e -> {
                String u = txtUser.getText();
                String p = new String(txtPass.getPassword());
                
                if(u.isEmpty() || p.isEmpty()) { 
                    JOptionPane.showMessageDialog(this, "Fill all fields."); 
                    return; 
                }
                
                if(frame.getDb().registerUser(u, p)) {
                    JOptionPane.showMessageDialog(this, "Account Created! Please Login.");
                    frame.switchPanel("LOGIN");
                } else {
                    JOptionPane.showMessageDialog(this, "Username already taken.");
                }
            });

            add(card);
        }
    }

 // ==========================================
    // 3. EVACUEE DASHBOARD (Certificate / ID Style)
    // ==========================================
    public static class EvacueeFormPanel extends JPanel {
        
        private MainFrame frame;
        private JTextField txtName, txtAddr, txtMem;
        private JComboBox<String> cbStat;
        private JButton btnAction, btnLogout; 
        private JLabel lblHeader, lblReliefStatus;
        private JPanel cardPanel; // Ang puting "ID" card

        public EvacueeFormPanel(MainFrame frame) {
            this.frame = frame;
            setLayout(new GridBagLayout()); // Center everything
            setBackground(new Color(230, 230, 230)); // Background ng screen

            // --- THE ID CARD PANEL ---
            cardPanel = new JPanel(new GridBagLayout());
            cardPanel.setBackground(Color.WHITE);
            // Border na mukhang card
            cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(30, 40, 30, 40)
            ));

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5); 
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.gridx = 0;

            // 1. LOGO & HEADER
            gbc.gridy = 0; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
            cardPanel.add(loadLogo("🏛️"), gbc); // Load logo

            gbc.gridy = 1; 
            JLabel lblBrgy = new JLabel("BARANGAY EVACUATION SYSTEM", SwingConstants.CENTER);
            lblBrgy.setFont(new Font("Serif", Font.BOLD, 14));
            lblBrgy.setForeground(Color.GRAY);
            cardPanel.add(lblBrgy, gbc);

            gbc.gridy = 2; gbc.insets = new Insets(0, 0, 20, 0);
            lblHeader = new JLabel("FAMILY IDENTIFICATION", SwingConstants.CENTER); 
            lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 22));
            lblHeader.setForeground(new Color(33, 37, 41));
            cardPanel.add(lblHeader, gbc);

            // 2. INPUT FIELDS (Form)
            gbc.gridwidth = 1; gbc.insets = new Insets(5, 0, 5, 10);
            
            gbc.gridy = 3; gbc.gridx = 0; 
            cardPanel.add(new JLabel("Head of Family:"), gbc);
            gbc.gridx = 1; 
            txtName = createStyledField(); cardPanel.add(txtName, gbc);

            gbc.gridy = 4; gbc.gridx = 0; 
            cardPanel.add(new JLabel("Home Address:"), gbc);
            gbc.gridx = 1; 
            txtAddr = createStyledField(); cardPanel.add(txtAddr, gbc);

            gbc.gridy = 5; gbc.gridx = 0; 
            cardPanel.add(new JLabel("Total Members:"), gbc);
            gbc.gridx = 1; 
            txtMem = createStyledField(); cardPanel.add(txtMem, gbc);

            gbc.gridy = 6; gbc.gridx = 0; 
            cardPanel.add(new JLabel("Vulnerability:"), gbc);
            gbc.gridx = 1; 
            cbStat = new JComboBox<>(new String[]{"None", "Senior Citizen", "PWD", "Pregnant", "Single Parent"});
            cbStat.setBackground(Color.WHITE);
            cbStat.setPreferredSize(new Dimension(280, 40));
            cardPanel.add(cbStat, gbc);

            // 3. RELIEF STATUS BADGE
            gbc.gridy = 7; gbc.gridx = 0; gbc.gridwidth = 2; gbc.insets = new Insets(15, 0, 15, 0);
            lblReliefStatus = new JLabel("RELIEF STATUS: PENDING", SwingConstants.CENTER);
            lblReliefStatus.setOpaque(true);
            lblReliefStatus.setBackground(new Color(255, 193, 7)); // Yellow default
            lblReliefStatus.setForeground(Color.BLACK);
            lblReliefStatus.setFont(new Font("Segoe UI", Font.BOLD, 14));
            lblReliefStatus.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
            cardPanel.add(lblReliefStatus, gbc);

            // 4. BUTTONS
            gbc.gridy = 8;
            btnAction = new JButton("SUBMIT INFO"); 
            styleButton(btnAction, new Color(40, 167, 69), new Color(33, 136, 56));
            cardPanel.add(btnAction, gbc);

            gbc.gridy = 9; gbc.insets = new Insets(5, 0, 0, 0);
            btnLogout = new JButton("LOGOUT"); 
            btnLogout.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            btnLogout.setForeground(Color.RED);
            btnLogout.setContentAreaFilled(false);
            btnLogout.setBorderPainted(false);
            btnLogout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            cardPanel.add(btnLogout, gbc);

            add(cardPanel);

            // --- LOGIC ---
            
            // Auto-load data pag-open
            this.addComponentListener(new java.awt.event.ComponentAdapter() {
                public void componentShown(java.awt.event.ComponentEvent e) { loadUserData(); }
            });

            // Button Click Logic
            btnAction.addActionListener(e -> {
                String u = frame.getCurrentUser();
                
                // If button says "EDIT", enable fields only
                if (btnAction.getText().contains("EDIT")) {
                    enableFields(true);
                    btnAction.setText("SAVE CHANGES");
                    btnAction.setBackground(new Color(0, 123, 255)); // Blue
                    lblHeader.setText("EDITING DETAILS ✏️");
                    return;
                }

                // If button says "SUBMIT" or "SAVE"
                String n = txtName.getText(); 
                String a = txtAddr.getText(); 
                String mStr = txtMem.getText(); 
                String s = cbStat.getSelectedItem().toString();

                if(n.isEmpty() || a.isEmpty() || mStr.isEmpty()) {
                     JOptionPane.showMessageDialog(this, "Please fill all fields."); return;
                }

                try {
                    int m = Integer.parseInt(mStr);
                    boolean success;
                    if (btnAction.getText().contains("SAVE")) {
                         success = frame.getDb().updateEvacuee(u, n, a, m, s);
                    } else {
                         success = frame.getDb().addEvacuee(u, n, a, m, s);
                    }

                    if (success) {
                        JOptionPane.showMessageDialog(this, "Information Saved!");
                        loadUserData(); // Lock fields again
                    } else {
                        JOptionPane.showMessageDialog(this, "Error saving data.");
                    }
                } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Members must be a number."); }
            });
            
            btnLogout.addActionListener(e -> {
                txtName.setText(""); txtAddr.setText(""); txtMem.setText("");
                frame.switchPanel("LOGIN");
            });
        }

        private void loadUserData() {
            // [0]Name, [1]Address, [2]Members, [3]Status, [4]Relief
            String[] data = frame.getDb().getEvacueeDetails(frame.getCurrentUser());
            
            if (data != null) {
                // EXISTING USER -> Show Certificate
                txtName.setText(data[0]);
                txtAddr.setText(data[1]);
                txtMem.setText(data[2]);
                cbStat.setSelectedItem(data[3]);
                
                // Update Relief Badge Color
                String rStatus = data[4];
                lblReliefStatus.setText("RELIEF STATUS: " + rStatus.toUpperCase());
                if(rStatus.equalsIgnoreCase("Received")) {
                    lblReliefStatus.setBackground(new Color(40, 167, 69)); // Green
                    lblReliefStatus.setForeground(Color.WHITE);
                } else {
                    lblReliefStatus.setBackground(new Color(255, 193, 7)); // Yellow
                    lblReliefStatus.setForeground(Color.BLACK);
                }
                lblReliefStatus.setVisible(true);

                enableFields(false); // Lock
                btnAction.setText("EDIT DETAILS");
                btnAction.setBackground(Color.GRAY); 
                lblHeader.setText("FAMILY CERTIFICATE ✅");
                lblHeader.setForeground(new Color(40, 167, 69));

            } else {
                // NEW USER -> Show Form
                enableFields(true);
                txtName.setText(""); txtAddr.setText(""); txtMem.setText("");
                lblReliefStatus.setVisible(false); // Hide relief status kung wala pa
                btnAction.setText("SUBMIT INFO");
                btnAction.setBackground(new Color(40, 167, 69));
                lblHeader.setText("REGISTRATION FORM");
                lblHeader.setForeground(Color.BLACK);
            }
        }

        private void enableFields(boolean enabled) {
            txtName.setEditable(enabled);
            txtAddr.setEditable(enabled);
            txtMem.setEditable(enabled);
            cbStat.setEnabled(enabled);
        }
    }
    private static JLabel loadLogo(String fallbackEmoji) {
        String path = "logo.png";
        File f = new File(path);
        if (f.exists()) {
            ImageIcon icon = new ImageIcon(path);
            Image img = icon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
            return new JLabel(new ImageIcon(img));
        } else {
            JLabel lbl = new JLabel(fallbackEmoji, SwingConstants.CENTER);
            lbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 60));
            return lbl;
        }
    }

    private static JPanel createCard() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(new LineBorder(new Color(200, 200, 200), 1, true), new EmptyBorder(40, 40, 40, 40)));
        return card;
    }

    private static JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text); lbl.setFont(new Font("Segoe UI", Font.BOLD, 12)); lbl.setForeground(new Color(100, 100, 100)); return lbl;
    }

    private static JLabel createLink(String text) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER); lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13)); lbl.setForeground(new Color(0, 123, 255)); lbl.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); return lbl;
    }

    private static JTextField createStyledField() {
        JTextField f = new JTextField(20); f.setPreferredSize(new Dimension(280, 40)); f.setFont(new Font("Segoe UI", Font.PLAIN, 14)); f.setBorder(new CompoundBorder(new LineBorder(Color.LIGHT_GRAY, 1, true), new EmptyBorder(5, 10, 5, 10))); return f;
    }
    
    private static JPasswordField createStyledPasswordField() {
        JPasswordField f = new JPasswordField(20); f.setPreferredSize(new Dimension(280, 40)); f.setFont(new Font("Segoe UI", Font.PLAIN, 14)); f.setBorder(new CompoundBorder(new LineBorder(Color.LIGHT_GRAY, 1, true), new EmptyBorder(5, 10, 5, 10))); return f;
    }

    private static void styleButton(JButton b, Color normalColor, Color hoverColor) {
        b.setBackground(normalColor);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setPreferredSize(new Dimension(280, 45));
        b.setBorder(BorderFactory.createEmptyBorder()); 
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(hoverColor); }
            public void mouseExited(MouseEvent e) { b.setBackground(normalColor); }
            public void mousePressed(MouseEvent e) { b.setBackground(hoverColor.darker()); }
            public void mouseReleased(MouseEvent e) { b.setBackground(hoverColor); }
        });
    }
}