import javax.swing.*;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;

// NOTE: This class assumes ATMTransactionsUI, AccountManager, and DBConnection classes are available.

public class WithdrawalUI extends JFrame {

    private final ATMTransactionsUI parentFrame;
    private final String cardNumber;
    private final AccountManager accountManager = new AccountManager(); 
    
    private JTextField amountField;
    private JButton withdrawButton, backButton;

    // DocumentFilter to allow only numeric input (copied from your DepositUI structure)
    class NumericDocumentFilter extends DocumentFilter {
        @Override
        public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
            String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
            String newText = currentText.substring(0, offset) + string + currentText.substring(offset);
            if (newText.matches("\\d*\\.?\\d*")) {
                super.insertString(fb, offset, string, attr);
            }
        }
        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
            String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
            String tempText = currentText.substring(0, offset) + text + currentText.substring(offset + length);
            if (tempText.matches("\\d*\\.?\\d*")) {
                super.replace(fb, offset, length, text, attrs);
            }
        }
    }

    // CRITICAL: Constructor signature must match the call from ATMTransactionsUI
    public WithdrawalUI(ATMTransactionsUI parentFrame, String cardNumber) {
        this.parentFrame = parentFrame;
        this.cardNumber = cardNumber;
        
        // --- Frame Setup ---
        setTitle("Cash Withdrawal");
        setSize(600, 500); 
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // --- Main Content Panel with Background Image ---
        JPanel contentPane = createBackgroundPanel("atm.png"); 
        contentPane.setLayout(new GridBagLayout());
        this.setContentPane(contentPane);

        // --- Center Panel (Semi-Transparent) ---
        JPanel centerPanel = createCenterPanel();

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // --- Title Label ---
        JLabel titleLabel = new JLabel("ENTER WITHDRAWAL AMOUNT", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; centerPanel.add(titleLabel, gbc);

        // --- "Amount" Label and Field ---
        JLabel amountLabel = new JLabel("Amount (₹):", SwingConstants.RIGHT);
        amountLabel.setFont(new Font("Arial", Font.BOLD, 16));
        amountLabel.setForeground(Color.YELLOW);
        gbc.gridy = 1; gbc.gridwidth = 1; centerPanel.add(amountLabel, gbc);

        amountField = new JTextField(15);
        styleTextField(amountField);
        ((AbstractDocument) amountField.getDocument()).setDocumentFilter(new NumericDocumentFilter());
        gbc.gridx = 1; centerPanel.add(amountField, gbc);

        // --- Buttons Panel ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setOpaque(false);

        withdrawButton = new JButton("Withdraw");
        styleButton(withdrawButton, new Color(231, 76, 60), Color.WHITE); // Red for withdrawal
        
        backButton = new JButton("Back");
        styleButton(backButton, new Color(149, 165, 166), Color.WHITE); // Gray for back

        buttonPanel.add(withdrawButton);
        buttonPanel.add(backButton);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; centerPanel.add(buttonPanel, gbc);

        // Add the centered panel to the main content pane
        GridBagConstraints mainGBC = new GridBagConstraints();
        mainGBC.anchor = GridBagConstraints.CENTER;
        mainGBC.weightx = 1.0;
        mainGBC.weighty = 1.0;
        contentPane.add(centerPanel, mainGBC);

        // --- Action Listeners ---
        withdrawButton.addActionListener(e -> handleWithdrawal());
        backButton.addActionListener(e -> dispose());

        setVisible(true);
    }
    
    private void handleWithdrawal() {
        String amountText = amountField.getText();
        if (amountText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter an amount to withdraw.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            double amount = Double.parseDouble(amountText);
            
            if (amount <= 0) {
                JOptionPane.showMessageDialog(this, "Invalid amount. Please enter a positive number.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // --- ACTUAL WITHDRAWAL LOGIC ---
            if (accountManager.withdraw(cardNumber, amount)) {
                
                // CRITICAL STEP: Call the parent frame to refresh its balance display
                parentFrame.refreshBalance(); 

                JOptionPane.showMessageDialog(this, "Withdrawal of ₹" + String.format("%.2f", amount) + " successful.", "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                 // Check balance to provide specific error message
                 double currentBalance = accountManager.getBalance(cardNumber);
                 NumberFormat formatter = NumberFormat.getCurrencyInstance(Locale.of("en", "IN"));
                 
                 if (currentBalance != -1 && currentBalance < amount) {
                     JOptionPane.showMessageDialog(this, "Insufficient funds. Current balance: " + formatter.format(currentBalance), "Error", JOptionPane.ERROR_MESSAGE);
                 } else {
                     JOptionPane.showMessageDialog(this, "Withdrawal failed. System error.", "Error", JOptionPane.ERROR_MESSAGE);
                 }
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid amount. Please enter a valid number.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // --- Styling Methods (Copied from DepositUI for consistent look) ---

    private JPanel createBackgroundPanel(String imageFileName) {
        return new JPanel(new GridBagLayout()) {
            private Image backgroundImage;
            { 
                try {
                    // Assuming atm.png or a similar image exists in the classpath
                    ImageIcon icon = new ImageIcon(getClass().getResource(imageFileName));
                    backgroundImage = icon.getImage().getScaledInstance(600, 500, Image.SCALE_SMOOTH); 
                } catch (Exception e) {
                    System.err.println("Error loading background image: " + e.getMessage());
                }
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (backgroundImage != null) {
                    g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                } else {
                    g.setColor(new Color(44, 62, 80)); 
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
    }

    private JPanel createCenterPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(0, 0, 0, 180)); // Semi-transparent black background
        panel.setPreferredSize(new Dimension(380, 250)); 
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        return panel;
    }

    private void styleTextField(JTextField field) {
        field.setBackground(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(52, 152, 219), 2),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        field.setFont(new Font("Monospaced", Font.BOLD, 16));
        field.setHorizontalAlignment(JTextField.CENTER);
    }

    private void styleButton(JButton button, Color bgColor, Color fgColor) {
        button.setBackground(bgColor);
        button.setForeground(Color.BLACK);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setPreferredSize(new Dimension(120, 40));
    }
}