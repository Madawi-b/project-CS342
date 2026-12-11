package com.lostfound.lostandfound;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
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
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class SearchFrame extends JFrame {

    private final SearchDAO searchDAO = new SearchDAO();
    private final ItemDAO itemDAO = new ItemDAO();

    // The logged-in student, used to decide who may see a found item's description.
    private final long studentId;

    private List<Item> currentResults;

    private final JTextField searchField = new JTextField(18);
    private final JTextField locationField = new JTextField(14);
    private final JComboBox<Category> categoryBox = new JComboBox<>();
    private final JComboBox<String> typeBox = new JComboBox<>(new String[]{"All", "Lost", "Found"});
    private final JComboBox<String> statusBox = new JComboBox<>(new String[]{"All", "Open", "Returned", "Closed"});
    private final JLabel countLabel = new JLabel(" ");

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Title", "Type", "Category", "Location", "Date", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable resultsTable = new JTable(tableModel);

    public SearchFrame(long studentId) {
        this.studentId = studentId;

        setTitle("Search Lost & Found Items");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        add(buildFilterPanel(), BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);
        add(buildBottomPanel(), BorderLayout.SOUTH);

        loadCategories();
        addListeners();
        runSearch();

        setSize(900, 560);
        setLocationRelativeTo(null);
    }

    private JPanel buildFilterPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Search and filter"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;

        addField(panel, g, 0, 0, "Search:", searchField);
        addField(panel, g, 0, 2, "Category:", categoryBox);
        addField(panel, g, 0, 4, "Type:", typeBox);
        addField(panel, g, 1, 0, "Location:", locationField);
        addField(panel, g, 1, 2, "Status:", statusBox);
        return panel;
    }

    private void addField(JPanel panel, GridBagConstraints g, int row, int col,
                          String label, java.awt.Component field) {
        g.gridy = row;
        g.gridx = col;
        panel.add(new JLabel(label), g);
        g.gridx = col + 1;
        panel.add(field, g);
    }

    private JScrollPane buildTablePanel() {
        resultsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        resultsTable.setRowHeight(24);
        resultsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    showDetails();
                }
            }
        });
        JScrollPane scroll = new JScrollPane(resultsTable);
        scroll.setBorder(BorderFactory.createTitledBorder("Results"));
        return scroll;
    }

    private JPanel buildBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(0, 10, 8, 10));

        JButton detailsBtn = new JButton("View Details");
        JButton resetBtn = new JButton("Reset");
        JButton closeBtn = new JButton("Close");
        detailsBtn.addActionListener(e -> showDetails());
        resetBtn.addActionListener(e -> resetFilters());
        // Closes only this window; the Student Home menu stays open behind it.
        closeBtn.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.add(resetBtn);
        buttons.add(detailsBtn);
        buttons.add(closeBtn);

        panel.add(countLabel, BorderLayout.WEST);
        panel.add(buttons, BorderLayout.EAST);
        return panel;
    }

    private void loadCategories() {
        categoryBox.addItem(new Category(0, "All"));
        try {
            for (Category c : itemDAO.getCategories()) {
                categoryBox.addItem(c);
            }
        } catch (SQLException ex) {
            showError("Could not load the categories.");
        }
        categoryBox.setPreferredSize(new Dimension(150, categoryBox.getPreferredSize().height));
    }

    private void addListeners() {
        DocumentListener typing = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { runSearch(); }
            @Override
            public void removeUpdate(DocumentEvent e) { runSearch(); }
            @Override
            public void changedUpdate(DocumentEvent e) { runSearch(); }
        };
        searchField.getDocument().addDocumentListener(typing);
        locationField.getDocument().addDocumentListener(typing);
        categoryBox.addActionListener(e -> runSearch());
        typeBox.addActionListener(e -> runSearch());
        statusBox.addActionListener(e -> runSearch());
    }

    private void runSearch() {
        Category category = (Category) categoryBox.getSelectedItem();
        int categoryId = category == null ? 0 : category.getCategoryId();
        try {
            currentResults = searchDAO.search(
                    searchField.getText(),
                    categoryId,
                    valueOrNull(typeBox),
                    locationField.getText(),
                    valueOrNull(statusBox));
            tableModel.setRowCount(0);
            for (Item it : currentResults) {
                tableModel.addRow(new Object[]{
                    it.getItemId(), it.getTitle(), it.getReportType(), it.getCategoryName(),
                    it.getLocation(), it.getItemDate(), it.getStatus()
                });
            }
            countLabel.setText(currentResults.size() + " item(s) found");
        } catch (SQLException ex) {
            showError("Could not load the search results. Please try again later.");
        }
    }

    private String valueOrNull(JComboBox<String> box) {
        String value = (String) box.getSelectedItem();
        return value == null || "All".equals(value) ? null : value;
    }

    private void resetFilters() {
        searchField.setText("");
        locationField.setText("");
        categoryBox.setSelectedIndex(0);
        typeBox.setSelectedIndex(0);
        statusBox.setSelectedIndex(0);
        runSearch();
    }

    private void showDetails() {
        int row = resultsTable.getSelectedRow();
        if (row < 0 || currentResults == null || row >= currentResults.size()) {
            JOptionPane.showMessageDialog(this, "Please select an item from the table first.",
                    "No item selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Item it = currentResults.get(row);

        JTextArea area = new JTextArea(
                "Title: " + it.getTitle()
                + "\nType: " + it.getReportType()
                + "\nCategory: " + it.getCategoryName()
                + "\nLocation: " + it.getLocation()
                + "\nDate: " + it.getItemDate()
                + "\nStatus: " + it.getStatus()
                + "\n\nDescription:\n" + descriptionFor(it), 12, 36);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setCaretPosition(0);

        JOptionPane.showMessageDialog(this, new JScrollPane(area),
                "Item Details", JOptionPane.PLAIN_MESSAGE);
    }


    private String descriptionFor(Item it) {
        boolean isLost = "Lost".equals(it.getReportType());
        boolean isReporter = it.getReportedBy() == studentId;
        if (isLost || isReporter) {
            return it.getDescription();
        }
        return "Hidden to prevent false claims. If this item is yours, submit a claim "
                + "and describe it as proof of ownership.";
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void open(long studentId) {
        SwingUtilities.invokeLater(() -> new SearchFrame(studentId).setVisible(true));
    }
}
