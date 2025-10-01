import javax.swing.*;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent; 
import java.net.URL; 
import java.util.concurrent.TimeUnit; // Import for easy time conversion

public class ATMLoginUI extends JFrame implements ActionListener { 

    private final JTextField cardNumberField;
    private final JPasswordField pinField;
    private final JButton signInButton, clearButton, signUpButton;
    // New: Label to display status (e.g., "LOCKED OUT")
    private final JLabel statusLabel;
    
    // Timer for periodic lockout checks
    private final Timer lockoutTimer;
    
    // Instantiate AccountManager to use its methods
    private final AccountManager accountManager = new AccountManager(); 

    // Static field to pass logged-in user's Card Number
    private static String currentCardNumber = null;
    public static String getCurrentCardNumber() {
        return currentCardNumber;
    }
    
    // Custom DocumentFilter to restrict input to numeric and limit length
    private static class NumericDocumentFilter extends DocumentFilter {
        private final int maxLength;

        public NumericDocumentFilter(int maxLength) {
            this.maxLength = maxLength;
        }

        @Override
        public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
            if (string == null) return;
            if ((fb.getDocument().getLength() + string.length()) <= maxLength) {
                if (string.matches("\\d+")) {
                    super.insertString(fb, offset, string, attr);
                }
            }
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
            if (text == null) return;
            if ((fb.getDocument().getLength() - length + text.length()) <= maxLength) {
                if (text.matches("\\d+") || text.isEmpty()) {
                    super.replace(fb, offset, length, text, attrs);
                }
            }
        }
    }

    public ATMLoginUI() {
        // --- Frame Setup ---
        setTitle("AUTOMATED TELLER MACHINE");
        setSize(800, 600); 
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null); 
        setResizable(false);
        
        // --- Main Content Panel with Background Image and Fallback ---
        JPanel contentPane = new JPanel() {
            private Image backgroundImage;
            private boolean isImageLoaded = false;
            
            // Initialization block to load the image once
            { 
                try {
    
                    URL imageUrl = getClass().getResource("atm.png"); 
                    if (imageUrl != null) {
                        ImageIcon atmIcon = new ImageIcon(imageUrl);
                        backgroundImage = atmIcon.getImage();
                        isImageLoaded = true;
                    } else {
                        System.err.println("WARNING: ATM background image (atm.png) not found. Using solid color fallback.");
                    }
                } catch (Exception e) {
                    System.err.println("ERROR loading ATM background image: " + e.getMessage());
                }
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (isImageLoaded) {
                    // Draw image scaled to fit the window
                    g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                } else {
                    // Draw fallback color
                    g.setColor(new Color(173, 216, 230)); 
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        contentPane.setLayout(new GridBagLayout());
        this.setContentPane(contentPane);

        // --- Centered Panel Setup ---
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);
        contentPane.add(centerPanel, new GridBagConstraints());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // --- UI Components Setup ---
        JLabel titleLabel = new JLabel("WELCOME TO ATM LOGIN");
        styleLabel(titleLabel);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        centerPanel.add(titleLabel, gbc);
        
        // Status Label (NEW)
        statusLabel = new JLabel("Enter card details to begin.");
        statusLabel.setForeground(Color.black);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 16));
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        centerPanel.add(statusLabel, gbc);


        // Card Number
        JLabel cardNumberLabel = new JLabel("Card Number:");
        styleLabel(cardNumberLabel);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 1; gbc.anchor = GridBagConstraints.EAST;
        centerPanel.add(cardNumberLabel, gbc);
        
        cardNumberField = new JTextField(15);
        styleTextField(cardNumberField);
        ((AbstractDocument) cardNumberField.getDocument()).setDocumentFilter(new NumericDocumentFilter(10));
        gbc.gridx = 1; gbc.gridy = 2; gbc.anchor = GridBagConstraints.WEST;
        centerPanel.add(cardNumberField, gbc);
        
        // Add listener to card field to check status dynamically
        cardNumberField.addActionListener(this::checkLockoutStatus);


        // PIN
        JLabel pinLabel = new JLabel("PIN:");
        styleLabel(pinLabel);
        gbc.gridx = 0; gbc.gridy = 3; gbc.anchor = GridBagConstraints.EAST;
        centerPanel.add(pinLabel, gbc);

        pinField = new JPasswordField(15);
        styleTextField(pinField);
        ((AbstractDocument) pinField.getDocument()).setDocumentFilter(new NumericDocumentFilter(4));
        gbc.gridx = 1; gbc.gridy = 3; gbc.anchor = GridBagConstraints.WEST;
        centerPanel.add(pinField, gbc);

        // --- Buttons ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setOpaque(false);

        signInButton = new JButton("Sign In");
        styleButton(signInButton, new Color(46, 204, 113), Color.WHITE); 
        clearButton = new JButton("Clear");
        styleButton(clearButton, new Color(231, 76, 60), Color.WHITE);
        signUpButton = new JButton("Sign Up");
        styleButton(signUpButton, new Color(52, 152, 219), Color.WHITE);

        buttonPanel.add(signInButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(signUpButton);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; gbc.insets = new Insets(20, 8, 8, 8);
        centerPanel.add(buttonPanel, gbc);

        // --- Action Listeners ---
        signInButton.addActionListener(this);
        clearButton.addActionListener(this);
        signUpButton.addActionListener(this);
        
        // Initialize and start the periodic lockout check timer
        lockoutTimer = new Timer(5000, e -> checkLockoutStatus(null)); // Check every 5 seconds
        lockoutTimer.start();
        
        setVisible(true);
    }
    
    /**
     * Helper method to centralize the status check and UI update.
     */
    private void checkLockoutStatus(ActionEvent e) {
        String cardNumber = cardNumberField.getText().trim();
        if (cardNumber.isEmpty()) {
            statusLabel.setText("Enter card details to begin.");
            signInButton.setEnabled(false); // Disable until a card number is entered
            return;
        }
        
        // Call the new AccountManager method (assuming you added it)
        long minutesLeft = accountManager.getLockoutTimeRemaining(cardNumber);

        if (minutesLeft > 0) {
            // Card is locked!
            statusLabel.setForeground(new Color(231, 76, 60)); // Red
            statusLabel.setText(
                String.format("ACCOUNT LOCKED. Try again in approx. %d minutes.", minutesLeft)
            );
            signInButton.setEnabled(false);
            pinField.setEnabled(false);
            
        } else {
            // Not locked
            statusLabel.setForeground(Color.YELLOW);
            statusLabel.setText("Enter PIN and click Sign In.");
            signInButton.setEnabled(true);
            pinField.setEnabled(true);
        }
    }
    
    // --- ActionListener Implementation ---
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == signInButton) {
            attemptLogin();
        } else if (e.getSource() == clearButton) {
            cardNumberField.setText("");
            pinField.setText("");
            // Re-run status check after clearing fields
            checkLockoutStatus(null); 
        } else if (e.getSource() == signUpButton) {
            // NOTE: Assuming SignUpUI class exists
            new SignUpUI(); 
            this.setVisible(false); // Hide login frame
            lockoutTimer.stop(); // Stop the timer when navigating away
        } else if (e.getSource() == cardNumberField) {
             // Handle action event (Enter key pressed) on card field
             checkLockoutStatus(null);
        }
    }

    // --- CRITICAL LOGIN LOGIC USING ACCOUNT MANAGER ---
    private void attemptLogin() {
        String cardNumber = cardNumberField.getText().trim();
        String pin = new String(pinField.getPassword());

        if (cardNumber.isEmpty() || pin.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter card number and PIN.", "Login Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // IMPORTANT: Perform a pre-check to give the user the right message if they are still locked out
        if (!signInButton.isEnabled()) {
            JOptionPane.showMessageDialog(this, statusLabel.getText(), "Login Blocked", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean loginSuccessful = accountManager.validateLogin(cardNumber, pin);

        if (loginSuccessful) {
            // Login successful!
            currentCardNumber = cardNumber; 
            JOptionPane.showMessageDialog(this, "Login Successful! Redirecting...", "Success", JOptionPane.INFORMATION_MESSAGE);
            
            try {
                // Stop the timer before launching the next screen
                lockoutTimer.stop(); 
                new ATMTransactionsUI(currentCardNumber); 
                dispose(); 
            } catch (Exception launchEx) {
                System.err.println("\nCRITICAL ERROR LAUNCHING ATMTransactionsUI:");
                launchEx.printStackTrace();
                JOptionPane.showMessageDialog(this, "Internal error launching transaction screen. Check console.", "Launch Error", JOptionPane.ERROR_MESSAGE);
            }
            
        } else {
            // Login failed (Invalid card/pin or inactive card handled inside AccountManager)
            // After a failure, immediately re-check the status in case the 5th strike happened.
            checkLockoutStatus(null);
            
            // Provide a generic failure message if not locked out
            if (signInButton.isEnabled()) {
                 JOptionPane.showMessageDialog(this, "Invalid Card Number or PIN.", "Login Error", JOptionPane.ERROR_MESSAGE);
            } else {
                 // If the button is now disabled, the lockout message is already on the screen
                 JOptionPane.showMessageDialog(this, statusLabel.getText(), "Login Blocked", JOptionPane.WARNING_MESSAGE);
            }
        }
    }


    // Helper methods (styleLabel, styleTextField, styleButton)
    private void styleLabel(final JLabel label) {
        label.setFont(new Font("Arial", Font.BOLD, 24));
        label.setForeground(Color.white);
    }

    private void styleTextField(final JTextField field) {
        field.setBackground(new Color(255, 255, 255, 200));
        field.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        field.setFont(new Font("Monospaced", Font.PLAIN, 14));
        field.setPreferredSize(new Dimension(200, 30));
    }

    private void styleButton(final JButton button, final Color bgColor, final Color fgColor) {
        button.setBackground(bgColor);
        button.setForeground(Color.BLACK); // Button Text Color
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setPreferredSize(new Dimension(110, 40));
    }


    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Error setting Look and Feel: " + e.getMessage());
        }
        SwingUtilities.invokeLater(ATMLoginUI::new);
    }
}