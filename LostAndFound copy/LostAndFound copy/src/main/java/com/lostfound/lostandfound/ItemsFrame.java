package com.lostfound.lostandfound;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 * Student 1 - Items Management screen.
 * Add / edit / delete / change status of the lost & found reports of ONE student.
 * The student id comes from the login screen (Student 5).
 */
public class ItemsFrame extends JFrame {

    private final long currentStudentId;
    private final ItemDAO itemDAO = new ItemDAO();

    // the items currently shown in the table (same order as the rows)
    private List<Item> currentItems;

    // form fields
    private final JTextField titleField = new JTextField(20);
    private final JComboBox<String> typeBox = new JComboBox<>(new String[]{"Lost", "Found"});
    private final JComboBox<Category> categoryBox = new JComboBox<>();
    private final JTextField locationField = new JTextField(20);
    private final JTextField dateField = new JTextField(LocalDate.now().toString(), 10);
    private final JTextArea descriptionArea = new JTextArea(4, 20);

    // table
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Title", "Type", "Category", "Location", "Date", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable itemsTable = new JTable(tableModel);

    public ItemsFrame(long currentStudentId) {
        this.currentStudentId = currentStudentId;

        setTitle("My Reports - Items Management");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        add(buildFormPanel(), BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);
        add(buildButtonsPanel(), BorderLayout.SOUTH);

        loadCategories();
        loadItems();

        pack();
        setSize(900, 620);
        setLocationRelativeTo(null);
    }

    // ------------------------------------------------------------------ GUI
    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Report details"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;

        addRow(panel, g, 0, "Item name:", titleField, "Report type:", typeBox);
        addRow(panel, g, 1, "Category:", categoryBox, "Location:", locationField);
        addRow(panel, g, 2, "Date (yyyy-MM-dd):", dateField, null, null);

        g.gridx = 0; g.gridy = 3; g.gridwidth = 1;
        panel.add(new JLabel("Description:"), g);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        g.gridx = 1; g.gridwidth = 3;
        panel.add(new JScrollPane(descriptionArea), g);
        return panel;
    }

    private void addRow(JPanel p, GridBagConstraints g, int row,
                        String label1, java.awt.Component field1,
                        String label2, java.awt.Component field2) {
        g.gridy = row; g.gridwidth = 1;
        g.gridx = 0; p.add(new JLabel(label1), g);
        g.gridx = 1; p.add(field1, g);
        if (label2 != null) {
            g.gridx = 2; p.add(new JLabel(label2), g);
            g.gridx = 3; p.add(field2, g);
        }
    }

    private JScrollPane buildTablePanel() {
        itemsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        itemsTable.setRowHeight(24);
        // when a row is selected, copy it into the form so it can be edited
        itemsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelectedRow();
            }
        });
        JScrollPane scroll = new JScrollPane(itemsTable);
        scroll.setBorder(BorderFactory.createTitledBorder("My reports"));
        return scroll;
    }

    private JPanel buildButtonsPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));

        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton closeBtn = new JButton("Mark as Closed");
        JButton reopenBtn = new JButton("Re-open");
        JButton clearBtn = new JButton("Clear form");

        addBtn.addActionListener(e -> addItem());
        updateBtn.addActionListener(e -> updateItem());
        deleteBtn.addActionListener(e -> deleteItem());
        closeBtn.addActionListener(e -> changeStatus("Closed"));
        reopenBtn.addActionListener(e -> changeStatus("Open"));
        clearBtn.addActionListener(e -> clearForm());

        panel.add(addBtn);
        panel.add(updateBtn);
        panel.add(deleteBtn);
        panel.add(closeBtn);
        panel.add(reopenBtn);
        panel.add(clearBtn);
        return panel;
    }

    // ------------------------------------------------------------ loading data
    private void loadCategories() {
        try {
            categoryBox.removeAllItems();
            for (Category c : itemDAO.getCategories()) {
                categoryBox.addItem(c);
            }
        } catch (SQLException ex) {
            showError("Could not load categories:\n" + ex.getMessage());
        }
    }

    private void loadItems() {
        try {
            currentItems = itemDAO.getItemsByStudent(currentStudentId);
            tableModel.setRowCount(0);
            for (Item it : currentItems) {
                tableModel.addRow(new Object[]{
                    it.getItemId(), it.getTitle(), it.getReportType(), it.getCategoryName(),
                    it.getLocation(), it.getItemDate(), it.getStatus()
                });
            }
        } catch (SQLException ex) {
            showError("Could not load reports:\n" + ex.getMessage());
        }
    }

    private void fillFormFromSelectedRow() {
        int row = itemsTable.getSelectedRow();
        if (row < 0 || currentItems == null || row >= currentItems.size()) {
            return;
        }
        Item it = currentItems.get(row);
        titleField.setText(it.getTitle());
        typeBox.setSelectedItem(it.getReportType());
        for (int i = 0; i < categoryBox.getItemCount(); i++) {
            if (categoryBox.getItemAt(i).getCategoryId() == it.getCategoryId()) {
                categoryBox.setSelectedIndex(i);
                break;
            }
        }
        locationField.setText(it.getLocation());
        dateField.setText(it.getItemDate().toString());
        descriptionArea.setText(it.getDescription());
    }

    private void clearForm() {
        titleField.setText("");
        typeBox.setSelectedIndex(0);
        if (categoryBox.getItemCount() > 0) {
            categoryBox.setSelectedIndex(0);
        }
        locationField.setText("");
        dateField.setText(LocalDate.now().toString());
        descriptionArea.setText("");
        itemsTable.clearSelection();
    }

    // --------------------------------------------------------------- actions
    private void addItem() {
        Item item = readForm();
        if (item == null) {
            return; // an error message was already shown
        }
        try {
            itemDAO.addItem(item);
            JOptionPane.showMessageDialog(this, "Report added successfully.");
            clearForm();
            loadItems();
        } catch (SQLException ex) {
            showError("Could not add the report:\n" + ex.getMessage());
        }
    }

    private void updateItem() {
        Item selected = getSelectedItem();
        if (selected == null) {
            return;
        }
        Item item = readForm();
        if (item == null) {
            return;
        }
        item.setItemId(selected.getItemId());
        try {
            if (itemDAO.updateItem(item)) {
                JOptionPane.showMessageDialog(this, "Report updated successfully.");
                loadItems();
            } else {
                showError("The report was not updated (a Returned report cannot be edited).");
            }
        } catch (SQLException ex) {
            showError("Could not update the report:\n" + ex.getMessage());
        }
    }

    private void deleteItem() {
        Item selected = getSelectedItem();
        if (selected == null) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete the report \"" + selected.getTitle() + "\"?",
                "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (itemDAO.deleteItem(selected.getItemId(), currentStudentId)) {
                JOptionPane.showMessageDialog(this, "Report deleted.");
                clearForm();
                loadItems();
            } else {
                showError("The report was not deleted (a Returned report cannot be deleted).");
            }
        } catch (SQLException ex) {
            showError("Could not delete the report:\n" + ex.getMessage());
        }
    }

    private void changeStatus(String newStatus) {
        Item selected = getSelectedItem();
        if (selected == null) {
            return;
        }
        if ("Returned".equals(selected.getStatus())) {
            showError("This item was already returned. Its status cannot be changed.");
            return;
        }
        try {
            if (itemDAO.changeStatus(selected.getItemId(), currentStudentId, newStatus)) {
                JOptionPane.showMessageDialog(this, "Status changed to " + newStatus + ".");
                loadItems();
            } else {
                showError("The status was not changed.");
            }
        } catch (SQLException ex) {
            showError("Could not change the status:\n" + ex.getMessage());
        }
    }

    // ------------------------------------------------------------ validation
    /** Reads the form and checks it. Returns null (after showing a message) if something is wrong. */
    private Item readForm() {
        String title = titleField.getText().trim();
        String location = locationField.getText().trim();
        String description = descriptionArea.getText().trim();
        String dateText = dateField.getText().trim();
        Category category = (Category) categoryBox.getSelectedItem();

        if (title.isEmpty()) { return invalid("Item name is required."); }
        if (title.length() > 150) { return invalid("Item name must be 150 characters or less."); }
        if (category == null) { return invalid("Please choose a category."); }
        if (location.isEmpty()) { return invalid("Location is required."); }
        if (location.length() > 180) { return invalid("Location must be 180 characters or less."); }
        if (dateText.isEmpty()) { return invalid("Date is required."); }
        if (description.isEmpty()) { return invalid("Description is required."); }

        LocalDate date;
        try {
            date = LocalDate.parse(dateText); // expects yyyy-MM-dd
        } catch (DateTimeParseException ex) {
            return invalid("Date must be in the format yyyy-MM-dd (example: 2026-12-04).");
        }
        if (date.isAfter(LocalDate.now())) {
            return invalid("The date cannot be in the future.");
        }

        Item item = new Item();
        item.setTitle(title);
        item.setDescription(description);
        item.setReportType((String) typeBox.getSelectedItem());
        item.setCategoryId(category.getCategoryId());
        item.setLocation(location);
        item.setItemDate(date);
        item.setReportedBy(currentStudentId);
        return item;
    }

    private Item invalid(String message) {
        JOptionPane.showMessageDialog(this, message, "Missing or wrong data", JOptionPane.WARNING_MESSAGE);
        return null;
    }

    private Item getSelectedItem() {
        int row = itemsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a report from the table first.");
            return null;
        }
        return currentItems.get(row);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    /** Lets other screens (the student menu from Student 5) open this window. */
    public static void open(long studentId) {
        SwingUtilities.invokeLater(() -> new ItemsFrame(studentId).setVisible(true));
    }
}
