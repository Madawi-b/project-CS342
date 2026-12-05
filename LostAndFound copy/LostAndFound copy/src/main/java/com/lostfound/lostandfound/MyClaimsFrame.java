
package com.lostfound.lostandfound;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Student 3 - View and track student claims.
 */
public class MyClaimsFrame extends JFrame {

    private final ClaimDAO claimDAO;

    private List<Claim> claims = new ArrayList<>();

    private final DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final DefaultTableModel tableModel =
            new DefaultTableModel(
                    new String[]{"Claim ID", "Item",
                        "Date", "Status"}, 0) {

                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final JTable claimsTable = new JTable(tableModel);

    public MyClaimsFrame(long studentId) {

        this.claimDAO = new ClaimDAO(studentId);

        setTitle("My Claims");
        setSize(750, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initComponents();
        loadClaims();
    }

    private void initComponents() {

        JPanel panel = new JPanel(new BorderLayout(10, 15));

        panel.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel(
                "My Claims", SwingConstants.CENTER);

        title.setFont(new Font("Arial", Font.BOLD, 24));

        panel.add(title, BorderLayout.NORTH);

        claimsTable.setRowHeight(28);

        claimsTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        claimsTable.getTableHeader()
                .setReorderingAllowed(false);

        // Display each status using a different color
        claimsTable.getColumnModel().getColumn(3)
                .setCellRenderer(new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value,
                    boolean isSelected, boolean hasFocus,
                    int row, int column) {

                super.getTableCellRendererComponent(
                        table, value, isSelected,
                        hasFocus, row, column);

                if (!isSelected) {

                    String status = String.valueOf(value);

                    switch (status) {

                        case "Approved":
                            setForeground(new Color(0, 128, 0));
                            break;

                        case "Rejected":
                            setForeground(Color.RED);
                            break;

                        case "Pending":
                            setForeground(new Color(180, 110, 0));
                            break;

                        default:
                            setForeground(table.getForeground());
                    }
                }

                return this;
            }
        });

        panel.add(new JScrollPane(claimsTable),
                BorderLayout.CENTER);

        JButton refreshButton = new JButton("Refresh");
        JButton detailsButton = new JButton("View Details");
        JButton closeButton = new JButton("Close");

        refreshButton.addActionListener(e -> loadClaims());

        detailsButton.addActionListener(e -> viewDetails());

        closeButton.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout());

        buttons.add(refreshButton);
        buttons.add(detailsButton);
        buttons.add(closeButton);

        panel.add(buttons, BorderLayout.SOUTH);

        add(panel);
    }

    // Load claims belonging to the current student
    private void loadClaims() {

        tableModel.setRowCount(0);
        claims = new ArrayList<>();

        try {

            claims = claimDAO.getStudentClaims();

            for (Claim claim : claims) {

                tableModel.addRow(new Object[]{
                    claim.getClaimId(),
                    claim.getItemTitle(),
                    claim.getCreatedAt().format(formatter),
                    claim.getStatus()
                });
            }

        } catch (SQLException e) {

            String message = "Unable to load claims. "
                    + "Please check the database connection.";

            if ("45000".equals(e.getSQLState())) {
                message = e.getMessage();
            }

            JOptionPane.showMessageDialog(this,
                    message,
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // Display full details of the selected claim
    private void viewDetails() {

        int selectedRow = claimsTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(this,
                    "Please select a claim.");

            return;
        }

        int modelRow =
                claimsTable.convertRowIndexToModel(selectedRow);

        Claim claim = claims.get(modelRow);

        String reviewedDate =
                claim.getReviewedAt() == null
                ? "Not reviewed yet"
                : claim.getReviewedAt().format(formatter);

        String details =
                "Claim ID: " + claim.getClaimId()
                + "\nItem: " + claim.getItemTitle()
                + "\nStatus: " + claim.getStatus()
                + "\nSubmitted: "
                + claim.getCreatedAt().format(formatter)
                + "\nReviewed: " + reviewedDate
                + "\n\n" + claim.getClaimDetails();

        JTextArea detailsArea =
                new JTextArea(details, 12, 35);

        detailsArea.setEditable(false);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);

        JOptionPane.showMessageDialog(this,
                new JScrollPane(detailsArea),
                "Claim Details",
                JOptionPane.INFORMATION_MESSAGE);
    }
}
