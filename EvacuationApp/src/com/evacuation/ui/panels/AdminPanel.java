package com.evacuation.ui.panels;

import com.evacuation.ui.MainFrame;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.print.*;
import com.evacuation.database.DatabaseHandler;

public class AdminPanel extends JPanel {
    
    private MainFrame frame;
    private JTable table;
    private JLabel lblTotal, lblReceived, lblStatus;
    private JTextField txtStock, txtSearch, txtAnnounce;
    private JProgressBar progDist, progStock; // New Progress Bars
    
    // UI Layout Components
    private CardLayout cardLayout;
    private JPanel centerContainer; 
    private JPanel bottomMenuPanel;
    
    // Form Components
    private JTextField fName, fAddr, fMem;
    private JComboBox<String> fStat;
    
    private int currentStock = 0;

    public AdminPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout());

        // --- 1. HEADER ---
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.LIGHT_GRAY);
        header.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel title = new JLabel("  ADMIN CONTROL CENTER", SwingConstants.LEFT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.add(title, BorderLayout.WEST);
        
        JPanel annPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        annPanel.setOpaque(false);
        txtAnnounce = new JTextField(20);
        JButton btnPost = new JButton("📢 Post");
        btnPost.setBackground(Color.ORANGE);
        annPanel.add(new JLabel("Announcement: ")); annPanel.add(txtAnnounce); annPanel.add(btnPost);
        header.add(annPanel, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // --- 2. CENTER (CardLayout: Table vs Form) ---
        cardLayout = new CardLayout();
        centerContainer = new JPanel(cardLayout);
        
        centerContainer.add(createDashboardView(), "DASHBOARD");
        centerContainer.add(createFormView(), "FORM");
        add(centerContainer, BorderLayout.CENTER);

        // --- 3. BOTTOM MENU ---
        bottomMenuPanel = new JPanel();
        bottomMenuPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JButton btnAdd = new JButton("➕ Add Walk-in");
        btnAdd.setBackground(new Color(40, 167, 69)); btnAdd.setForeground(Color.WHITE);
        
        JButton btnMark = new JButton("📦 Mark as Received");
        btnMark.setBackground(new Color(0, 123, 255)); btnMark.setForeground(Color.WHITE);
        
        JButton btnPrint = new JButton("🖨️ Print Stub");
        JButton btnDel = new JButton("❌ Delete");
        JButton btnRef = new JButton("Refresh");
        JButton btnOut = new JButton("Logout");
        btnOut.setBackground(Color.RED); btnOut.setForeground(Color.WHITE);

        bottomMenuPanel.add(btnAdd); bottomMenuPanel.add(btnMark); bottomMenuPanel.add(btnPrint); 
        bottomMenuPanel.add(btnDel); bottomMenuPanel.add(btnRef); bottomMenuPanel.add(btnOut);
        add(bottomMenuPanel, BorderLayout.SOUTH);

        // --- LOGIC / LISTENERS ---

        // Switch to Form Mode
        btnAdd.addActionListener(e -> {
            fName.setText(""); fAddr.setText(""); fMem.setText("");
            cardLayout.show(centerContainer, "FORM");
            bottomMenuPanel.setVisible(false);
        });

        btnPost.addActionListener(e -> {
            if(!txtAnnounce.getText().isEmpty()) {
                frame.getDb().postAnnouncement(txtAnnounce.getText());
                JOptionPane.showMessageDialog(this, "Posted!"); txtAnnounce.setText("");
            }
        });

        btnMark.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row != -1) {
                if(table.getValueAt(row, 5).toString().equals("Received")) {
                    JOptionPane.showMessageDialog(this, "Already received!"); return;
                }
                frame.getDb().markReliefReceived(table.getValueAt(row, 0).toString());
                updateStockDisplay(-1); refreshData(); 
                JOptionPane.showMessageDialog(this, "Marked & Logged!");
            } else JOptionPane.showMessageDialog(this, "Select a family.");
        });

        btnDel.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row != -1 && JOptionPane.showConfirmDialog(this, "Delete this record?") == 0) {
                frame.getDb().deleteEvacuee(table.getValueAt(row, 0).toString());
                refreshData();
            } else if(row == -1) JOptionPane.showMessageDialog(this, "Select row to delete.");
        });

        btnPrint.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row != -1) printStub(table.getValueAt(row, 1).toString(), table.getValueAt(row, 0).toString(), table.getValueAt(row, 3).toString());
            else JOptionPane.showMessageDialog(this, "Select a family.");
        });

        btnRef.addActionListener(e -> refreshData());
        btnOut.addActionListener(e -> frame.switchPanel("LOGIN"));
    }

    // --- VIEW 1: DASHBOARD (Stats + Colored Table) ---
    private JPanel createDashboardView() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Stats Panel with Progress Bars
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 10, 10));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        lblTotal = new JLabel("0"); 
        statsPanel.add(createStatCard("Total Families", lblTotal, new Color(23, 162, 184)));

        // Received Progress Bar
        JPanel p2 = new JPanel(new BorderLayout());
        p2.setBorder(BorderFactory.createTitledBorder("Relief Distribution"));
        progDist = new JProgressBar(0, 100); progDist.setStringPainted(true);
        lblReceived = new JLabel("0 / 0"); lblReceived.setHorizontalAlignment(SwingConstants.CENTER);
        p2.add(lblReceived, BorderLayout.NORTH); p2.add(progDist, BorderLayout.CENTER);
        statsPanel.add(p2);

        // Stock Progress Bar
        JPanel p3 = new JPanel(new BorderLayout());
        p3.setBorder(BorderFactory.createTitledBorder("Inventory Level"));
        progStock = new JProgressBar(0, 200); progStock.setValue(100); progStock.setStringPainted(true);
        progStock.setForeground(new Color(40, 167, 69));
        
        txtStock = new JTextField("100", 5);
        JButton btnSetStock = new JButton("Set");
        btnSetStock.addActionListener(e -> { try { currentStock = Integer.parseInt(txtStock.getText()); refreshData(); } catch(Exception ex){} });
        lblStatus = new JLabel(" OK ");
        
        JPanel stockCtrl = new JPanel(new BorderLayout());
        stockCtrl.add(txtStock, BorderLayout.CENTER); stockCtrl.add(btnSetStock, BorderLayout.EAST);
        p3.add(stockCtrl, BorderLayout.NORTH); p3.add(progStock, BorderLayout.CENTER);
        statsPanel.add(p3);

        // Search Bar
        JPanel searchP = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchP.add(new JLabel("  🔍 Search (Name/ID): "));
        txtSearch = new JTextField(25);
        JButton btnLogs = new JButton("📜 View Audit Logs");
        btnLogs.setBackground(Color.GRAY); btnLogs.setForeground(Color.WHITE);
        
        txtSearch.addKeyListener(new KeyAdapter() { public void keyReleased(KeyEvent e) { table.setModel(frame.getDb().searchEvacuees(txtSearch.getText())); }});
        btnLogs.addActionListener(e -> showAuditLogs());
        searchP.add(txtSearch); searchP.add(Box.createHorizontalStrut(20)); searchP.add(btnLogs);

        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.add(statsPanel, BorderLayout.NORTH);
        topContainer.add(searchP, BorderLayout.SOUTH);
        panel.add(topContainer, BorderLayout.NORTH);
        
        // TABLE WITH COLORING
        table = new JTable();
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String vulnStatus = table.getValueAt(row, 4).toString();
                String reliefStatus = table.getValueAt(row, 5).toString();

                if ("Received".equals(reliefStatus)) {
                    c.setBackground(new Color(212, 237, 218)); c.setForeground(new Color(21, 87, 36));
                } else {
                    c.setBackground(Color.WHITE); c.setForeground(Color.BLACK);
                }
                
                if (!"Received".equals(reliefStatus) && (vulnStatus.contains("Senior") || vulnStatus.contains("PWD") || vulnStatus.contains("Pregnant"))) {
                    c.setForeground(Color.RED); c.setFont(c.getFont().deriveFont(Font.BOLD));
                } else if (!"Received".equals(reliefStatus)) {
                    c.setFont(c.getFont().deriveFont(Font.PLAIN));
                }

                if (isSelected) { c.setBackground(new Color(0, 123, 255)); c.setForeground(Color.WHITE); }
                return c;
            }
        });

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    // --- VIEW 2: ADD FORM (Seamless) ---
    private JPanel createFormView() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10); gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JLabel title = new JLabel("NEW WALK-IN REGISTRATION");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22)); title.setForeground(new Color(40, 167, 69));
        
        fName = new JTextField(25); fAddr = new JTextField(25); fMem = new JTextField(5);
        fStat = new JComboBox<>(new String[]{"None", "Senior Citizen", "PWD", "Pregnant", "Single Parent"});
        
        JButton btnSave = new JButton("💾 SAVE RECORD");
        btnSave.setBackground(new Color(40, 167, 69)); btnSave.setForeground(Color.WHITE); btnSave.setPreferredSize(new Dimension(150, 40));
        JButton btnCancel = new JButton("❌ CANCEL");
        btnCancel.setBackground(Color.GRAY); btnCancel.setForeground(Color.WHITE);
        
        gbc.gridx=0; gbc.gridy=0; gbc.gridwidth=2; panel.add(title, gbc);
        gbc.gridy=1; panel.add(new JSeparator(), gbc);
        gbc.gridwidth=1;
        gbc.gridy=2; gbc.gridx=0; panel.add(new JLabel("Full Name (Head):"), gbc); gbc.gridx=1; panel.add(fName, gbc);
        gbc.gridy=3; gbc.gridx=0; panel.add(new JLabel("Address/Purok:"), gbc); gbc.gridx=1; panel.add(fAddr, gbc);
        gbc.gridy=4; gbc.gridx=0; panel.add(new JLabel("Members:"), gbc); gbc.gridx=1; panel.add(fMem, gbc);
        gbc.gridy=5; gbc.gridx=0; panel.add(new JLabel("Vulnerability:"), gbc); gbc.gridx=1; panel.add(fStat, gbc);
        
        JPanel btnP = new JPanel(new FlowLayout(FlowLayout.RIGHT)); btnP.setBackground(Color.WHITE);
        btnP.add(btnCancel); btnP.add(btnSave);
        gbc.gridy=6; gbc.gridx=0; gbc.gridwidth=2; panel.add(btnP, gbc);
        
        btnCancel.addActionListener(e -> { cardLayout.show(centerContainer, "DASHBOARD"); bottomMenuPanel.setVisible(true); });
        
        btnSave.addActionListener(e -> {
            try {
                if(frame.getDb().addEvacuee("WALK-IN", fName.getText(), fAddr.getText(), Integer.parseInt(fMem.getText()), fStat.getSelectedItem().toString())) {
                    JOptionPane.showMessageDialog(this, "Registered!"); refreshData();
                    cardLayout.show(centerContainer, "DASHBOARD"); bottomMenuPanel.setVisible(true);
                } else JOptionPane.showMessageDialog(this, "DB Error");
            } catch(Exception ex) { JOptionPane.showMessageDialog(this, "Invalid Inputs"); }
        });
        return panel;
    }

    // --- HELPERS ---
    private JPanel createStatCard(String title, JLabel label, Color color) {
        JPanel p = new JPanel(new BorderLayout()); p.setBackground(color);
        JLabel t = new JLabel(title); t.setForeground(Color.WHITE); t.setHorizontalAlignment(SwingConstants.CENTER);
        label.setForeground(Color.WHITE); label.setHorizontalAlignment(SwingConstants.CENTER); label.setFont(new Font("Arial", Font.BOLD, 24));
        p.add(t, BorderLayout.NORTH); p.add(label, BorderLayout.CENTER); return p;
    }

    private void updateStockDisplay(int change) {
        try { int s = Integer.parseInt(txtStock.getText()); if(s+change >= 0) txtStock.setText(String.valueOf(s+change)); } catch(Exception e){}
    }
    
    public void refreshData() {
        table.setModel(frame.getDb().getEvacueeTableData());
        int[] s = frame.getDb().getStats();
        lblTotal.setText(String.valueOf(s[0]));
        lblReceived.setText(s[2] + " / " + s[0]);
        
        progDist.setMaximum(s[0] == 0 ? 1 : s[0]); progDist.setValue(s[2]);
        
        try {
            int stock = Integer.parseInt(txtStock.getText());
            int needed = s[0] - s[2];
            progStock.setValue(stock);
            progStock.setForeground(stock < needed ? Color.RED : new Color(40, 167, 69));
        } catch (Exception e) {}
    }

    private void showAuditLogs() {
        JDialog d = new JDialog(frame, "System Audit Trail", true);
        d.setSize(600, 400); d.setLocationRelativeTo(frame);
        JTable logTable = new JTable(frame.getDb().getLogs());
        d.add(new JScrollPane(logTable)); d.setVisible(true);
    }

    private void printStub(String name, String id, String mem) {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setPrintable((g, pf, pi) -> {
            if (pi > 0) return Printable.NO_SUCH_PAGE;
            Graphics2D g2 = (Graphics2D) g; g2.translate(pf.getImageableX(), pf.getImageableY());
            g2.drawRect(10, 10, 200, 150); 
            g2.drawString("EVACUATION STUB", 50, 30);
            g2.drawString("ID: FAM-" + id, 30, 60);
            g2.drawString(name, 30, 80);
            g2.drawString("Members: " + mem, 30, 100);
            return Printable.PAGE_EXISTS;
        });
        if (job.printDialog()) try { job.print(); } catch (PrinterException e) {}
    }
}