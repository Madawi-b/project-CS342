/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package com.lostfound.lostandfound;


import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * AdminPanel - Admin dashboard (Student 4).
 * Open it after a successful ADMIN login (role = 'Admin'):
 * new AdminPanel(adminId, adminName).setVisible(true);
 *
 * Tabs: All Items | Review Claims | Categories
 */
public class AdminPanel extends JFrame {

    private final AdminDao dao;

    private DefaultTableModel itemsModel, claimsModel, catModel;
    private JTable itemsTable, claimsTable, catTable;
    private JTextField catField, descField;
    private JComboBox<String> claimFilter;

    /** Small holder so the category JComboBox shows the name but keeps the id. */
    private static class Cat {
        final int id;
        final String name;

        Cat(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    public AdminPanel(long adminId, String adminName) {
        super("Admin Panel - Lost & Found");

        this.dao = new AdminDao(adminId);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(900, 550);
        setLocationRelativeTo(null);

        JLabel welcome = new JLabel("  Welcome, " + adminName + " (Admin)");
        welcome.setFont(welcome.getFont().deriveFont(Font.BOLD, 15f));
        welcome.setBorder(BorderFactory.createEmptyBorder(8, 4, 8, 4));

        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab("All Items", buildItemsTab());
        tabs.addTab("Review Claims", buildClaimsTab());
        tabs.addTab("Categories", buildCategoriesTab());

        tabs.addChangeListener(e -> refreshAll());

        // ===== Header: welcome + logout button =====
        JButton logout = new JButton("Logout");
        logout.addActionListener(e -> logout());

        JPanel logoutPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        logoutPanel.add(logout);

        JPanel header = new JPanel(new BorderLayout());
        header.add(welcome, BorderLayout.WEST);
        header.add(logoutPanel, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        refreshAll();
    }

    // ================= Logout =================

    private void logout() {

        if (JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Logout",
                JOptionPane.YES_NO_OPTION
        ) != JOptionPane.YES_OPTION) {
            return;
        }

        dispose();
        new LoginFrame().setVisible(true);
    }

    // ================= Tabs =================

    private JPanel buildItemsTab() {

        itemsModel = newModel(
                "ID", "Title", "Category", "Type",
                "Location", "Status", "Reported By"
        );

        itemsTable = new JTable(itemsModel);
        itemsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JButton edit = new JButton("Edit");
        JButton delete = new JButton("Delete");
        JButton refresh = new JButton("Refresh");

        edit.addActionListener(e -> editSelectedItem());
        delete.addActionListener(e -> deleteSelectedItem());
        refresh.addActionListener(e -> loadItems());

        return tablePanel(itemsTable, edit, delete, refresh);
    }

    private JPanel buildClaimsTab() {

        claimsModel = newModel(
                "Claim ID", "Item", "Student",
                "Claim Details", "Status", "Submitted At"
        );

        claimsTable = new JTable(claimsModel);
        claimsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Status filter (default: Pending, the claims that need review)
        claimFilter = new JComboBox<>(
                new String[]{"All", "Pending", "Approved", "Rejected"}
        );
        claimFilter.setSelectedItem("Pending");
        claimFilter.addActionListener(e -> loadClaims());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        top.add(new JLabel("Show claims:"));
        top.add(claimFilter);

        JButton details = new JButton("View Details");
        details.addActionListener(e -> showClaimDetails());

        JButton approve = new JButton("Approve");
        JButton reject = new JButton("Reject");
        JButton refresh = new JButton("Refresh");

        approve.addActionListener(e -> reviewClaim(true));
        reject.addActionListener(e -> reviewClaim(false));
        refresh.addActionListener(e -> loadClaims());

        JPanel p = tablePanel(claimsTable, details, approve, reject, refresh);
        p.add(top, BorderLayout.NORTH);

        return p;
    }

    private JPanel buildCategoriesTab() {

        catModel = newModel("ID", "Category Name", "Description");

        catTable = new JTable(catModel);
        catTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        catField = new JTextField(12);
        descField = new JTextField(16);

        // Fill the text fields when a row is selected
        catTable.getSelectionModel().addListSelectionListener(e -> {

            int r = catTable.getSelectedRow();

            if (!e.getValueIsAdjusting() && r >= 0) {

                catField.setText(catModel.getValueAt(r, 1).toString());

                Object d = catModel.getValueAt(r, 2);
                descField.setText(d == null ? "" : d.toString());
            }
        });

        JButton add = new JButton("Add");
        JButton update = new JButton("Update");
        JButton delete = new JButton("Delete");

        add.addActionListener(e -> addCategory());
        update.addActionListener(e -> updateCategory());
        delete.addActionListener(e -> deleteCategory());

        JPanel south = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));

        south.add(new JLabel("Category name:"));
        south.add(catField);

        south.add(new JLabel("Description:"));
        south.add(descField);

        south.add(add);
        south.add(update);
        south.add(delete);

        JPanel p = new JPanel(new BorderLayout());

        p.add(new JScrollPane(catTable), BorderLayout.CENTER);
        p.add(south, BorderLayout.SOUTH);

        return p;
    }

    private JPanel tablePanel(JTable table, JButton... buttons) {

        JPanel south = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));

        for (JButton b : buttons) {
            south.add(b);
        }

        JPanel p = new JPanel(new BorderLayout());

        p.add(new JScrollPane(table), BorderLayout.CENTER);
        p.add(south, BorderLayout.SOUTH);

        return p;
    }

    private DefaultTableModel newModel(String... cols) {

        return new DefaultTableModel(cols, 0) {

            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
    }

    // ================= Loading =================

    private void refreshAll() {
        loadItems();
        loadClaims();
        loadCategories();
    }

    private void loadItems() {
        fill(itemsModel, () -> dao.getAllItems());
    }

    private void loadClaims() {

        String selected = (String) claimFilter.getSelectedItem();
        String status = "All".equals(selected) ? null : selected;

        fill(claimsModel, () -> dao.getClaims(status));
    }

    private void loadCategories() {
        fill(catModel, () -> dao.getCategories());
    }

    private interface Loader {
        List<Object[]> load() throws SQLException;
    }

    private void fill(DefaultTableModel model, Loader loader) {

        try {

            List<Object[]> rows = loader.load();

            model.setRowCount(0);

            for (Object[] r : rows) {
                model.addRow(r);
            }

        } catch (SQLException ex) {
            handle(ex);
        }
    }

    // ================= Items =================

    private void editSelectedItem() {

        int r = itemsTable.getSelectedRow();

        if (r < 0) {
            warn("Please select an item first.");
            return;
        }

        long itemId = ((Number) itemsModel.getValueAt(r, 0)).longValue();

        JTextField title = new JTextField(
                itemsModel.getValueAt(r, 1).toString(), 20
        );

        JTextField location = new JTextField(
                String.valueOf(itemsModel.getValueAt(r, 4)), 20
        );

        JComboBox<Cat> catBox = new JComboBox<>();

        // "Returned" is set only by approving a claim, and a returned item cannot be reopened.
        String currentStatus = String.valueOf(itemsModel.getValueAt(r, 5));
        boolean returned = "Returned".equals(currentStatus);

        JComboBox<String> statusBox = new JComboBox<>(
                returned ? new String[]{"Returned"} : new String[]{"Open", "Closed"}
        );

        statusBox.setSelectedItem(currentStatus);
        statusBox.setEnabled(!returned);

        try {

            String currentCat = itemsModel.getValueAt(r, 2).toString();

            for (Object[] c : dao.getCategories()) {

                Cat cat = new Cat(((Number) c[0]).intValue(), (String) c[1]);

                catBox.addItem(cat);

                if (cat.name.equals(currentCat)) {
                    catBox.setSelectedItem(cat);
                }
            }

        } catch (SQLException ex) {
            handle(ex);
            return;
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));

        form.add(new JLabel("Title:"));
        form.add(title);

        form.add(new JLabel("Category:"));
        form.add(catBox);

        form.add(new JLabel("Location:"));
        form.add(location);

        form.add(new JLabel("Status:"));
        form.add(statusBox);

        if (JOptionPane.showConfirmDialog(
                this,
                form,
                "Edit Item",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        ) != JOptionPane.OK_OPTION) {
            return;
        }

        String newTitle = title.getText().trim();
        String newLocation = location.getText().trim();

        if (newTitle.isEmpty() || newLocation.isEmpty()) {
            warn("Title and location are required.");
            return;
        }

        if (newTitle.length() > 150) {
            warn("Title must be 150 characters or less.");
            return;
        }

        if (newLocation.length() > 180) {
            warn("Location must be 180 characters or less.");
            return;
        }

        try {

            Cat selected = (Cat) catBox.getSelectedItem();

            if (selected == null) {
                warn("Please select a category.");
                return;
            }

            dao.updateItem(
                    itemId,
                    newTitle,
                    selected.id,
                    newLocation,
                    (String) statusBox.getSelectedItem()
            );

            info("Item updated successfully.");

            loadItems();

        } catch (SQLException ex) {
            handle(ex);
        }
    }

    private void deleteSelectedItem() {

        int r = itemsTable.getSelectedRow();

        if (r < 0) {
            warn("Please select an item first.");
            return;
        }

        long id = ((Number) itemsModel.getValueAt(r, 0)).longValue();

        if (JOptionPane.showConfirmDialog(
                this,
                "Delete this item report permanently?\nAll claims related to it will be deleted too.",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        ) != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            dao.deleteItem(id);

            info("Item deleted.");

            loadItems();
            loadClaims();

        } catch (SQLException ex) {
            handle(ex);
        }
    }

    // ================= Claims =================

    private void reviewClaim(boolean approve) {

        int r = claimsTable.getSelectedRow();

        if (r < 0) {
            warn("Please select a claim first.");
            return;
        }

        String current = String.valueOf(claimsModel.getValueAt(r, 4));

        if (!"Pending".equals(current)) {
            warn("This claim has already been reviewed.");
            return;
        }

        long claimId = ((Number) claimsModel.getValueAt(r, 0)).longValue();

        String action = approve ? "approve" : "reject";

        if (JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to " + action + " this claim?",
                "Confirm",
                JOptionPane.YES_NO_OPTION
        ) != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            boolean ok = approve
                    ? dao.approveClaim(claimId)
                    : dao.rejectClaim(claimId);

            if (ok) {

                info(approve
                        ? "Claim approved. The item is now marked as Returned."
                        : "Claim rejected.");

            } else {

                warn("This claim has already been reviewed.");
            }

            loadClaims();
            loadItems();

        } catch (SQLException ex) {
            handle(ex);
        }
    }

    private void showClaimDetails() {

        int r = claimsTable.getSelectedRow();

        if (r < 0) {
            warn("Please select a claim first.");
            return;
        }

        JTextArea ta = new JTextArea(
                String.valueOf(claimsModel.getValueAt(r, 3)), 8, 35
        );

        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setEditable(false);

        JOptionPane.showMessageDialog(
                this,
                new JScrollPane(ta),
                "Claim Details",
                JOptionPane.PLAIN_MESSAGE
        );
    }

    // ================= Categories =================

    private void addCategory() {

        String name = catField.getText().trim();
        String desc = descField.getText().trim();

        if (!validCategory(name, desc)) {
            return;
        }

        try {

            dao.addCategory(name, desc);

            catField.setText("");
            descField.setText("");

            loadCategories();

        } catch (SQLException ex) {
            handle(ex);
        }
    }

    private void updateCategory() {

        int r = catTable.getSelectedRow();

        if (r < 0) {
            warn("Please select a category first.");
            return;
        }

        String name = catField.getText().trim();
        String desc = descField.getText().trim();

        if (!validCategory(name, desc)) {
            return;
        }

        try {

            dao.updateCategory(
                    ((Number) catModel.getValueAt(r, 0)).intValue(),
                    name,
                    desc
            );

            loadCategories();
            loadItems();

        } catch (SQLException ex) {
            handle(ex);
        }
    }

    private void deleteCategory() {

        int r = catTable.getSelectedRow();

        if (r < 0) {
            warn("Please select a category first.");
            return;
        }

        int id = ((Number) catModel.getValueAt(r, 0)).intValue();

        try {

            if (dao.countItemsInCategory(id) > 0) {

                warn("Cannot delete a category that is used by existing items.");
                return;
            }

            if (JOptionPane.showConfirmDialog(
                    this,
                    "Delete this category?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION
            ) != JOptionPane.YES_OPTION) {
                return;
            }

            dao.deleteCategory(id);

            catField.setText("");
            descField.setText("");

            loadCategories();

        } catch (SQLException ex) {
            handle(ex);
        }
    }

    private boolean validCategory(String name, String desc) {

        if (name.isEmpty()) {
            warn("Category name is required.");
            return false;
        }

        if (name.length() > 80) {
            warn("Category name must be 80 characters or less.");
            return false;
        }

        if (desc.length() > 255) {
            warn("Description must be 255 characters or less.");
            return false;
        }

        return true;
    }

    // ================= Messages / error handling =================

    private void handle(SQLException ex) {

        String state = ex.getSQLState();

        if ("45000".equals(state)) {

            // Messages with this state are written by us (triggers / requireAdmin), so they are safe to show.
            warn(ex.getMessage());

        } else if (state != null && state.startsWith("23")) {

            warn("This operation conflicts with existing data (duplicate name or related records).");

        } else {

            error("A database error occurred. Please try again later.");
        }
    }

    private void info(String m) {

        JOptionPane.showMessageDialog(
                this, m, "Success", JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void warn(String m) {

        JOptionPane.showMessageDialog(
                this, m, "Warning", JOptionPane.WARNING_MESSAGE
        );
    }

    private void error(String m) {

        JOptionPane.showMessageDialog(
                this, m, "Error", JOptionPane.ERROR_MESSAGE
        );
    }
}
