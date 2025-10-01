import javax.swing.*;
import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.JOptionPane; 

public class ATMTransactionsUI extends JFrame {

    private final String cardNumber;
    // NOTE: This assumes AccountManager class is available.
    private final AccountManager accountManager = new AccountManager(); 
    private final NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(new Locale("en", "IN")); 
    
    private JLabel screenOutputLabel; 
    private static final String ATM_BACKGROUND_IMAGE = "atm_screen.png"; 

    public ATMTransactionsUI(String cardNumber) {
        this.cardNumber = cardNumber; 

        setTitle("ATM Transactions - Card: " + cardNumber);
        setSize(800, 600); 
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null); 
        setResizable(false);
        
        // --- 1. Main Content Panel: Image Background
        JPanel mainPanel = new JPanel(null) {
            private Image backgroundImage;

            { 
                try {
                    ImageIcon icon = new ImageIcon(getClass().getResource(ATM_BACKGROUND_IMAGE));
                    if (icon.getImageLoadStatus() == MediaTracker.COMPLETE) {
                        backgroundImage = icon.getImage().getScaledInstance(800, 600, Image.SCALE_SMOOTH);
                    } else {
                        System.err.println("Warning: ATM background image not found or failed to load.");
                        setBackground(Color.DARK_GRAY); 
                    }
                } catch (Exception e) {
                    System.err.println("Error loading ATM background image: " + e.getMessage());
                    setBackground(Color.DARK_GRAY);
                }
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (backgroundImage != null) {
                    g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                }
            }
        };
        this.setContentPane(mainPanel);

        // --- 2. Define Screen Area and Button Zones ---
        int screenDisplayX = 190;
        int screenDisplayY = 110;
        int screenDisplayWidth = 420;
        int screenDisplayHeight = 220; 

        int leftButtonX = 75;
        int rightButtonX = 605; 
        int buttonWidth = 120; 
        int buttonHeight = 40;
        int buttonSpacingY = 10; 

        // --- 3. Functional Screen Content (Unified Output) ---
        JPanel functionalScreenContent = new JPanel(new GridBagLayout());
        functionalScreenContent.setOpaque(true); 
        functionalScreenContent.setBackground(new Color(30, 30, 30)); 
        functionalScreenContent.setBounds(screenDisplayX, screenDisplayY, screenDisplayWidth, screenDisplayHeight);

        screenOutputLabel = new JLabel("Welcome! Please select your transaction.", SwingConstants.CENTER);
        screenOutputLabel.setFont(new Font("Arial", Font.BOLD, 20));
        screenOutputLabel.setForeground(Color.GREEN); 
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        functionalScreenContent.add(screenOutputLabel, gbc);
        
        mainPanel.add(functionalScreenContent);

        // --- 4. Overlay Functional Buttons with Actions ---
        int y1 = screenDisplayY + buttonHeight;
        int y2 = y1 + buttonHeight + buttonSpacingY;
        int y3 = y2 + buttonHeight + buttonSpacingY;
        
        // A new row of buttons for the left side (y4)
        int y4 = y3 + buttonHeight + buttonSpacingY; // Added for Service Request Button

        // Balance Enquiry (Black Text)
        JButton balanceEnquiryButton = createTransactionButton("Balance Enquiry", new Color(52, 152, 219), Color.BLACK);
        balanceEnquiryButton.setBounds(leftButtonX, y1, buttonWidth, buttonHeight);
        mainPanel.add(balanceEnquiryButton);
        balanceEnquiryButton.addActionListener(e -> updateBalanceDisplay());

        // Mini Statement (Black Text)
        JButton miniStatementButton = createTransactionButton("Mini Statement", new Color(155, 89, 182), Color.BLACK);
        miniStatementButton.setBounds(leftButtonX, y2, buttonWidth, buttonHeight);
        mainPanel.add(miniStatementButton);
        miniStatementButton.addActionListener(e -> launchMiniStatementUI());
        
        // PIN Change (Black Text)
        JButton pinChangeButton = createTransactionButton("PIN Change", new Color(241, 196, 15), Color.BLACK);
        pinChangeButton.setBounds(leftButtonX, y3, buttonWidth, buttonHeight);
        mainPanel.add(pinChangeButton);
        pinChangeButton.addActionListener(e -> launchPinChangeUI());

        JButton serviceRequestButton = createTransactionButton("Service Request", new Color(255, 105, 180), Color.BLACK); // Pink color
        serviceRequestButton.setBounds(leftButtonX, y4, buttonWidth, buttonHeight);
        mainPanel.add(serviceRequestButton);
        serviceRequestButton.addActionListener(e -> submitServiceRequest()); // Calls new method

        // Deposit (Black Text)
        JButton depositButton = createTransactionButton("Deposit", new Color(46, 204, 113), Color.BLACK);
        depositButton.setBounds(rightButtonX, y1, buttonWidth, buttonHeight); 
        mainPanel.add(depositButton);
        depositButton.addActionListener(e -> launchDepositUI()); 

        // Withdrawal (Black Text)
        JButton withdrawalButton = createTransactionButton("Withdrawal", new Color(231, 76, 60), Color.BLACK);
        withdrawalButton.setBounds(rightButtonX, y2, buttonWidth, buttonHeight);
        mainPanel.add(withdrawalButton);
        withdrawalButton.addActionListener(e -> launchWithdrawalUI()); 
        
        // Exit (Black Text)
        JButton exitButton = createTransactionButton("Exit", new Color(149, 165, 166), Color.BLACK);
        exitButton.setBounds(rightButtonX, y3, buttonWidth, buttonHeight);
        mainPanel.add(exitButton);
        exitButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Thank you for using the ATM. Goodbye!", "Exit", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        });

        showMessage("Welcome! Please select your transaction.", Color.GREEN);
        
        setVisible(true);
    }
    public void refreshBalance() {
        updateBalanceDisplay();
        showMessage("Transaction complete!", Color.GREEN);
    }

    /** Creates a styled button with a specific foreground color. */
    private JButton createTransactionButton(String text, Color bgColor, Color fgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14)); 
        button.setBackground(bgColor); 
        button.setForeground(fgColor); 
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2, true)); 
        button.setOpaque(true);
        return button;
    }

    private void showMessage(String text, Color color) {
        screenOutputLabel.setText(text);
        screenOutputLabel.setFont(new Font("Arial", Font.BOLD, 20));
        screenOutputLabel.setForeground(color);
    }

    // --- Transaction Handlers ---
    
    private void updateBalanceDisplay() {
        // Implementation relies on AccountManager.getBalance
        double balance = accountManager.getBalance(cardNumber);
        if (balance != -1) {
            String formattedBalance = currencyFormatter.format(balance);
            showMessage("<html><div style='text-align: center; margin-top: 30px;'>" +
                        "<div style='font-size: 18px;'>CURRENT BALANCE:</div>" +
                        "<div style='font-size: 36px; margin-top: 10px; color: white;'>" + formattedBalance + "</div>" +
                        "</div></html>", 
                        Color.GREEN); 
        } else {
            showMessage("ERROR: Failed to fetch balance.", Color.RED);
        }
    }
    
    // CRITICAL FIX: Pass arguments to DepositUI
    private void launchDepositUI() {
        try {
             new DepositUI(this, cardNumber); 
        } catch (Exception e) {
             showMessage("Error launching Deposit screen.", Color.RED);
             System.err.println("Error launching DepositUI: " + e.getMessage());
        }
    }

    // CRITICAL: Must pass arguments to WithdrawalUI
    private void launchWithdrawalUI() {
        try {
            new WithdrawalUI(this, cardNumber); 
        } catch (Exception e) {
             showMessage("Error launching Withdrawal screen.", Color.RED);
             System.err.println("Error launching WithdrawalUI: " + e.getMessage());
        }
    }
    
    // CRITICAL: Must pass arguments to MiniStatementUI
    private void launchMiniStatementUI() {
        try {
            new MiniStatementUI(cardNumber); 
        } catch (Exception e) {
            showMessage("Error launching Mini Statement screen.", Color.RED);
            System.err.println("Error launching MiniStatementUI: " + e.getMessage());
        }
    }

    // CRITICAL: Must pass arguments to PinChangeUI
    private void launchPinChangeUI() {
        try {
            new PinChangeUI(cardNumber); 
        } catch (Exception e) {
            showMessage("Error launching PIN Change screen.", Color.RED);
            System.err.println("Error launching PinChangeUI: " + e.getMessage());
        }
    }
private void submitServiceRequest() {
    // Launches the new JDialog window, passing 'this' (the parent JFrame) and the cardNumber
    new ServiceRequestUI(this, cardNumber);
}
}