import javax.swing.*;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.NumberFormat;
import java.util.Locale;

// NOTE: This class assumes ATMTransactionsUI and AccountManager classes are available.

public class DepositUI extends JFrame {

    // --- Critical Fields for Inter-Screen Communication ---
    private final ATMTransactionsUI parentFrame;
    private final String cardNumber;
    // Instantiate AccountManager to handle database/mock data operations
    private final AccountManager accountManager = new AccountManager(); 
    
    // --- UI Components ---
    private JTextField amountField;
    private JButton depositButton, backButton;

    // DocumentFilter to allow only numeric input and handle decimals
    class NumericDocumentFilter extends DocumentFilter {
        @Override
        public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
            // Allows numbers and a single optional decimal point
            String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
            String newText = currentText.substring(0, offset) + string + currentText.substring(offset);
            
            if (newText.matches("\\d*\\.?\\d*")) {
                super.insertString(fb, offset, string, attr);
            }
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
            // Allows numbers and a single optional decimal point
            String currentText = fb.getDocument().getText(0, fb.getDocument().getLength());
            String tempText = currentText.substring(0, offset) + text + currentText.substring(offset + length);
            
            if (tempText.matches("\\d*\\.?\\d*")) {
                super.replace(fb, offset, length, text, attrs);
            }
        }
    }

    // CRITICAL: Constructor now accepts parent frame (for callback) and card number
    public DepositUI(ATMTransactionsUI parentFrame, String cardNumber) {
        this.parentFrame = parentFrame;
        this.cardNumber = cardNumber;
        
        // --- Frame Setup ---
        setTitle("Cash Deposit");
        setSize(600, 500); 
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // --- Main Content Panel with Background Image ---
        JPanel contentPane = createBackgroundPanel("atm.png"); // Use your existing background image name
        contentPane.setLayout(new GridBagLayout());
        this.setContentPane(contentPane);

        // --- Center Panel (Semi-Transparent for Readability) ---
        JPanel centerPanel = createCenterPanel();

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // --- Title Label ---
        JLabel titleLabel = new JLabel("ENTER DEPOSIT AMOUNT", SwingConstants.CENTER);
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

        depositButton = new JButton("Deposit");
        // Style Deposit button (Green background, White text)
        styleButton(depositButton, new Color(46, 204, 113), Color.WHITE); 
        
        backButton = new JButton("Back");
        // Style Back button (Red background, White text)
        styleButton(backButton, new Color(231, 76, 60), Color.WHITE);

        buttonPanel.add(depositButton);
        buttonPanel.add(backButton);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; centerPanel.add(buttonPanel, gbc);

        // Add the centered panel to the main content pane
        GridBagConstraints mainGBC = new GridBagConstraints();
        mainGBC.anchor = GridBagConstraints.CENTER;
        mainGBC.weightx = 1.0;
        mainGBC.weighty = 1.0;
        contentPane.add(centerPanel, mainGBC);

        // --- Action Listeners ---
        depositButton.addActionListener(e -> handleDeposit());
        backButton.addActionListener(e -> dispose());

        setVisible(true);
    }
    
    private void handleDeposit() {
        String amountText = amountField.getText();
        if (amountText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter an amount to deposit.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            double amount = Double.parseDouble(amountText);
            
            if (amount <= 0) {
                JOptionPane.showMessageDialog(this, "Invalid amount. Please enter a positive number.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // --- ACTUAL DEPOSIT LOGIC ---
            if (accountManager.deposit(cardNumber, amount)) {
                
                // CRITICAL STEP: Call the parent frame to update the balance
                parentFrame.refreshBalance(); 

                // Format amount for display (Indian Rupees)
                NumberFormat formatter = NumberFormat.getCurrencyInstance(Locale.of("en", "IN"));
                JOptionPane.showMessageDialog(this, formatter.format(amount) + " deposited successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                 JOptionPane.showMessageDialog(this, "Deposit failed. System error or account not found.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid amount. Please enter a valid number.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // --- Styling Methods (Reusable across your UIs) ---

    private JPanel createBackgroundPanel(String imageFileName) {
        return new JPanel(new GridBagLayout()) {
            private Image backgroundImage;
            { 
                try {
                    ImageIcon icon = new ImageIcon(getClass().getResource(imageFileName));
                    // Scale the image to fit the frame size (600x500)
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
        // Semi-transparent black background
        panel.setBackground(new Color(0, 0, 0, 180)); 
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
        button.setPreferredSize(new Dimension(100, 40));
    }
}