
package com.lostfound.lostandfound;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

/**
 * Student 3 - Submit Ownership Claim.
 */
public class ClaimFrame extends JFrame {

    private final long studentId;
    private final ClaimDAO claimDAO;

    private final JComboBox<Item> itemCombo =
            new JComboBox<>();

    private final JTextArea reasonArea =
            new JTextArea(4, 30);

    private final JTextArea proofArea =
            new JTextArea(4, 30);

    public ClaimFrame(long studentId) {

        this.studentId = studentId;
        this.claimDAO = new ClaimDAO(studentId);

        setTitle("Submit Ownership Claim");
        setSize(550, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initComponents();
        loadItems();
    }

    private void initComponents() {

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Submit a Claim");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(title);
        panel.add(Box.createVerticalStrut(20));

        panel.add(new JLabel("Select Found Item:"));

        itemCombo.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 30));

        // Display item title and location in the list
        itemCombo.setRenderer(new DefaultListCellRenderer() {

            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {

                super.getListCellRendererComponent(
                        list, value, index,
                        isSelected, cellHasFocus);

                if (value instanceof Item) {
                    Item item = (Item) value;
                    setText(item.getTitle()
                            + " - " + item.getLocation());
                }

                return this;
            }
        });

        panel.add(itemCombo);
        panel.add(Box.createVerticalStrut(15));

        panel.add(new JLabel("Reason for Claim:"));

        reasonArea.setLineWrap(true);
        reasonArea.setWrapStyleWord(true);

        panel.add(new JScrollPane(reasonArea));
        panel.add(Box.createVerticalStrut(15));

        panel.add(new JLabel("Ownership Proof:"));

        proofArea.setLineWrap(true);
        proofArea.setWrapStyleWord(true);

        panel.add(new JScrollPane(proofArea));
        panel.add(Box.createVerticalStrut(15));

        JButton submitButton = new JButton("Submit Claim");
        JButton myClaimsButton = new JButton("My Claims");
        JButton refreshButton = new JButton("Refresh Items");
        JButton closeButton = new JButton("Close");

        submitButton.addActionListener(e -> submitClaim());

        refreshButton.addActionListener(e -> loadItems());

        closeButton.addActionListener(e -> dispose());

        myClaimsButton.addActionListener(e ->
                new MyClaimsFrame(studentId).setVisible(true));

        JPanel buttons = new JPanel(new GridLayout(2, 2, 8, 8));

        buttons.add(submitButton);
        buttons.add(myClaimsButton);
        buttons.add(refreshButton);
        buttons.add(closeButton);

        panel.add(buttons);

        add(panel);
    }

    // Load available Found items
    private void loadItems() {

        itemCombo.removeAllItems();

        try {

            for (Item item : claimDAO.getAvailableItems()) {
                itemCombo.addItem(item);
            }

        } catch (SQLException e) {
            showDatabaseError(e);
        }
    }

    // Submit a new claim
    private void submitClaim() {

        Item selectedItem = (Item) itemCombo.getSelectedItem();

        if (selectedItem == null) {

            JOptionPane.showMessageDialog(this,
                    "Please select an item.");

            return;
        }

        String reason = reasonArea.getText().trim();
        String proof = proofArea.getText().trim();

        if (reason.isEmpty() || proof.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Please enter the reason and ownership proof.");

            return;
        }

        try {

            boolean success = claimDAO.submitClaim(
                    selectedItem.getItemId(), reason, proof);

            if (success) {

                JOptionPane.showMessageDialog(this,
                        "Claim submitted successfully!"
                        + "\nStatus: Pending");

                reasonArea.setText("");
                proofArea.setText("");

            } else {

                JOptionPane.showMessageDialog(this,
                        "Unable to submit the claim.");
            }

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(this, e.getMessage());

        } catch (SQLException e) {

            showDatabaseError(e);
        }
    }

    // Display safe database error messages
    private void showDatabaseError(SQLException e) {

        String message;

        if ("45000".equals(e.getSQLState())) {

            message = e.getMessage();

        } else if (e.getErrorCode() == 1062) {

            message = "You already have a pending claim for this item.";

        } else {

            message = "Database operation failed. "
                    + "Please check the connection.";
        }

        JOptionPane.showMessageDialog(this,
                message,
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }
}
