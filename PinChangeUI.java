import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Arrays;

public class PinChangeUI extends JFrame {

    private final String cardNumber;
    private final AccountManager accountManager = new AccountManager();
    
    private JPasswordField oldPinField;
    private JPasswordField newPinField;
    private JPasswordField confirmPinField;

    // Constructor signature must match the call from ATMTransactionsUI
    public PinChangeUI(String cardNumber) {
        this.cardNumber = cardNumber;
        
        // --- Frame Setup ---
        setTitle("Change PIN");
        setSize(550, 400); 
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        
        // --- UI Setup (Using simple BorderLayout for clarity) ---
        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        contentPanel.setBackground(new Color(240, 240, 240));

        JLabel titleLabel = new JLabel("CHANGE YOUR ATM PIN", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        contentPanel.add(titleLabel, BorderLayout.NORTH);

        // --- Input Fields Panel ---
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBackground(new Color(255, 255, 255));
        inputPanel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 1: Old PIN
        JLabel oldPinLabel = new JLabel("Enter Old PIN (4-Digits):");
        oldPinLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        oldPinField = new JPasswordField(15);
        
        gbc.gridx = 0; gbc.gridy = 0; inputPanel.add(oldPinLabel, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; inputPanel.add(oldPinField, gbc);

        // Row 2: New PIN
        JLabel newPinLabel = new JLabel("Enter New PIN (4-Digits):");
        newPinLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        newPinField = new JPasswordField(15);
        
        gbc.gridx = 0; gbc.gridy = 1; inputPanel.add(newPinLabel, gbc);
        gbc.gridx = 1; inputPanel.add(newPinField, gbc);

        // Row 3: Confirm PIN
        JLabel confirmPinLabel = new JLabel("Confirm New PIN:");
        confirmPinLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        confirmPinField = new JPasswordField(15);
        
        gbc.gridx = 0; gbc.gridy = 2; inputPanel.add(confirmPinLabel, gbc);
        gbc.gridx = 1; inputPanel.add(confirmPinField, gbc);

        contentPanel.add(inputPanel, BorderLayout.CENTER);

        // --- Buttons Panel ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(new Color(240, 240, 240));
        
        JButton changeButton = new JButton("Change PIN");
        styleButton(changeButton, new Color(46, 204, 113), Color.WHITE); // Green
        
        JButton backButton = new JButton("Back");
        styleButton(backButton, new Color(149, 165, 166), Color.WHITE); // Gray
        
        buttonPanel.add(changeButton);
        buttonPanel.add(backButton);
        
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        // --- Action Listeners ---
        changeButton.addActionListener(e -> handleChangePin());
        backButton.addActionListener(e -> dispose());
        
        this.setContentPane(contentPanel);
        setVisible(true);
    }
    
    private void handleChangePin() {
        String oldPin = new String(oldPinField.getPassword());
        String newPin = new String(newPinField.getPassword());
        String confirmPin = new String(confirmPinField.getPassword());
        
        // --- Validation ---
        if (oldPin.isEmpty() || newPin.isEmpty() || confirmPin.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Assuming 4-digit PIN for ATMs
        if (newPin.length() != 4 || confirmPin.length() != 4) { 
            JOptionPane.showMessageDialog(this, "PIN must be exactly 4 digits.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (!newPin.equals(confirmPin)) {
            JOptionPane.showMessageDialog(this, "New PINs do not match.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (newPin.equals(oldPin)) {
             JOptionPane.showMessageDialog(this, "New PIN cannot be the same as the old PIN.", "Error", JOptionPane.ERROR_MESSAGE);
             return;
        }
        
        // --- ACTUAL PIN CHANGE LOGIC ---
        if (accountManager.pinChange(cardNumber, oldPin, newPin)) { 
            JOptionPane.showMessageDialog(this, "PIN changed successfully! Please use your new PIN for future logins.", "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            // Failure is likely due to incorrect Old PIN or a database error
            JOptionPane.showMessageDialog(this, "PIN change failed. Please verify your Old PIN.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void styleButton(JButton button, Color bgColor, Color fgColor) {
        button.setBackground(bgColor);
        button.setForeground(Color.BLACK);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setPreferredSize(new Dimension(150, 40));
    }
}