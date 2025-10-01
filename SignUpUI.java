import javax.swing.*;
import javax.swing.text.AbstractDocument;
import java.awt.*;
import java.util.Calendar;

public class SignUpUI extends JFrame {

    private final AccountManager accountManager = new AccountManager(); 

    // --- Theme Colors ---
    private static final Color PRIMARY_TEAL = new Color(0, 128, 128); // Dark Teal/Cyan
    private static final Color ACCENT_YELLOW = new Color(255, 204, 0); // Gold/Yellow Accent
    private static final Color BACKGROUND_LIGHT = new Color(245, 245, 245); // Off-White Background
    private static final Color SUCCESS_GREEN = new Color(46, 204, 113); 
    private static final Color BACK_RED = new Color(231, 76, 60);

    // --- Fonts ---
    private static final Font TITLE_FONT = new Font("Arial", Font.BOLD, 36);
    private static final Font LABEL_FONT = new Font("Arial", Font.BOLD, 16);
    private static final Font FIELD_FONT = new Font("Monospaced", Font.PLAIN, 15);
    private static final Font BUTTON_FONT = new Font("Arial", Font.BOLD, 16);

    // --- Form Fields ---
    // Panel 1: Personal Details
    private final JTextField nameField;
    private final JComboBox<Integer> dobDay, dobMonth, dobYear;
    private final JRadioButton maleButton, femaleButton, otherButton;
    private final JRadioButton singleButton, marriedButton;
    private final JTextField addressField;
    private final JTextField emailField;

    // Panel 2: Account Details
    private final JTextField cardNumberField;
    private final JPasswordField pinField;
    private final JPasswordField confirmPinField;
    private final JTextField initialDepositField;
    
    // Buttons
    private final JButton signUpButton, backButton;

    public SignUpUI() {
        // --- Frame Setup ---
        setTitle("New Account Registration");
        setSize(1000, 750); // Larger size
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false); 

        // --- Main Container Panel: BorderLayout ---
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BACKGROUND_LIGHT);
        
        // --- Header ---
        JPanel header = new JPanel();
        header.setBackground(PRIMARY_TEAL);
        JLabel title = new JLabel("SECURE ACCOUNT REGISTRATION");
        title.setFont(TITLE_FONT);
        title.setForeground(ACCENT_YELLOW);
        header.add(title);
        mainPanel.add(header, BorderLayout.NORTH);

        // --- Form Body (Split into two columns) ---
        JPanel formBody = new JPanel(new GridLayout(1, 2, 20, 0)); // 1 row, 2 columns
        formBody.setBorder(BorderFactory.createEmptyBorder(25, 40, 25, 40));
        formBody.setBackground(BACKGROUND_LIGHT);
        
        // --- Panel 1: Personal Details ---
        JPanel personalPanel = createFormPanel("Personal Details");
        personalPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PRIMARY_TEAL, 2),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 5, 10, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        int p_row = 0;

        // Name
        p_row = addLabelField(personalPanel, "Full Name:", gbc, 0, p_row);
        nameField = new JTextField(20);
        styleTextField(nameField);
        personalPanel.add(nameField, getFieldConstraints(gbc, 1, p_row - 1));

        // Date of Birth
        p_row = addLabelField(personalPanel, "Date of Birth:", gbc, 0, p_row);
        dobDay = new JComboBox<>(getNumbers(1, 31));
        dobMonth = new JComboBox<>(getNumbers(1, 12));
        dobYear = new JComboBox<>(getNumbers(1950, Calendar.getInstance().get(Calendar.YEAR) - 18));
        JPanel dobPanel = new JPanel(new GridLayout(1, 3, 5, 0));
        dobPanel.add(dobDay); dobPanel.add(dobMonth); dobPanel.add(dobYear);
        personalPanel.add(dobPanel, getFieldConstraints(gbc, 1, p_row - 1));
        
        // Gender
        p_row = addLabelField(personalPanel, "Gender:", gbc, 0, p_row);
        maleButton = new JRadioButton("Male"); femaleButton = new JRadioButton("Female"); otherButton = new JRadioButton("Other");
        ButtonGroup genderGroup = new ButtonGroup();
        genderGroup.add(maleButton); genderGroup.add(femaleButton); genderGroup.add(otherButton);
        JPanel genderPanel = createRadioPanel(maleButton, femaleButton, otherButton);
        personalPanel.add(genderPanel, getFieldConstraints(gbc, 1, p_row - 1));

        // Marital Status
        p_row = addLabelField(personalPanel, "Marital Status:", gbc, 0, p_row);
        singleButton = new JRadioButton("Single"); marriedButton = new JRadioButton("Married");
        ButtonGroup statusGroup = new ButtonGroup();
        statusGroup.add(singleButton); statusGroup.add(marriedButton);
        JPanel statusPanel = createRadioPanel(singleButton, marriedButton);
        personalPanel.add(statusPanel, getFieldConstraints(gbc, 1, p_row - 1));

        // Address
        p_row = addLabelField(personalPanel, "Address:", gbc, 0, p_row);
        addressField = new JTextField(20);
        styleTextField(addressField);
        personalPanel.add(addressField, getFieldConstraints(gbc, 1, p_row - 1));

        // Email Address
        p_row = addLabelField(personalPanel, "Email:", gbc, 0, p_row);
        emailField = new JTextField(20);
        styleTextField(emailField);
        personalPanel.add(emailField, getFieldConstraints(gbc, 1, p_row - 1));
        
        formBody.add(personalPanel);

        // --- Panel 2: Account Details ---
        JPanel accountPanel = createFormPanel("Account Details");
        accountPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PRIMARY_TEAL, 2),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        int a_row = 0;

        // Card Number
        a_row = addLabelField(accountPanel, "10-Digit Card No.:", gbc, 0, a_row);
        cardNumberField = new JTextField(15);
        styleTextField(cardNumberField);
        // Requires NumericDocumentFilter.java
        ((AbstractDocument) cardNumberField.getDocument()).setDocumentFilter(new NumericDocumentFilter(10));
        accountPanel.add(cardNumberField, getFieldConstraints(gbc, 1, a_row - 1));

        // PIN
        a_row = addLabelField(accountPanel, "4-Digit PIN:", gbc, 0, a_row);
        pinField = new JPasswordField(15);
        styleTextField(pinField);
        ((AbstractDocument) pinField.getDocument()).setDocumentFilter(new NumericDocumentFilter(4));
        accountPanel.add(pinField, getFieldConstraints(gbc, 1, a_row - 1));

        // Confirm PIN
        a_row = addLabelField(accountPanel, "Confirm PIN:", gbc, 0, a_row);
        confirmPinField = new JPasswordField(15);
        styleTextField(confirmPinField);
        ((AbstractDocument) confirmPinField.getDocument()).setDocumentFilter(new NumericDocumentFilter(4));
        accountPanel.add(confirmPinField, getFieldConstraints(gbc, 1, a_row - 1));

        // Initial Deposit
        a_row = addLabelField(accountPanel, "Initial Deposit (€/₹):", gbc, 0, a_row);
        initialDepositField = new JTextField("1000.00", 15);
        styleTextField(initialDepositField);
        accountPanel.add(initialDepositField, getFieldConstraints(gbc, 1, a_row - 1));

        // Spacer to push fields to the top
        gbc.gridx = 0; gbc.gridy = a_row; gbc.gridwidth = 2; gbc.weighty = 1.0;
        accountPanel.add(Box.createVerticalGlue(), gbc);
        
        formBody.add(accountPanel);
        mainPanel.add(formBody, BorderLayout.CENTER);

        // --- Footer Buttons ---
        signUpButton = new JButton("CREATE ACCOUNT");
        styleButton(signUpButton, SUCCESS_GREEN, Color.BLACK); 
        
        backButton = new JButton("BACK TO LOGIN");
        styleButton(backButton, BACK_RED, Color.BLACK); 

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 50, 20));
        buttonPanel.setBackground(BACKGROUND_LIGHT);
        buttonPanel.add(signUpButton);
        buttonPanel.add(backButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
        
        // --- Action Listeners ---
        signUpButton.addActionListener(e -> attemptSignUp());
        backButton.addActionListener(e -> {
            dispose();
            // Optional: Re-open the login screen if 'Back' is pressed
            // new ATMLoginUI().setVisible(true);
        }); 

        setVisible(true);
    }
    
    // --- Helper Methods ---
    private JPanel createFormPanel(String title) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BACKGROUND_LIGHT);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(PRIMARY_TEAL),
            title,
            javax.swing.border.TitledBorder.LEFT,
            javax.swing.border.TitledBorder.TOP,
            LABEL_FONT.deriveFont(Font.BOLD, 20),
            PRIMARY_TEAL
        ));
        return panel;
    }

    private int addLabelField(JPanel panel, String text, GridBagConstraints gbc, int x, int y) {
        JLabel label = new JLabel(text);
        label.setFont(LABEL_FONT);
        label.setForeground(PRIMARY_TEAL);
        
        gbc.gridx = x; gbc.gridy = y; gbc.gridwidth = 1; gbc.anchor = GridBagConstraints.EAST;
        gbc.weightx = 0.0;
        panel.add(label, gbc);
        return y + 1;
    }

    private GridBagConstraints getFieldConstraints(GridBagConstraints gbc, int x, int y) {
        GridBagConstraints newGBC = (GridBagConstraints) gbc.clone();
        newGBC.gridx = x; newGBC.gridy = y; 
        newGBC.gridwidth = 1; newGBC.anchor = GridBagConstraints.WEST;
        newGBC.weightx = 1.0; // Allows field to expand
        return newGBC;
    }

    private JPanel createRadioPanel(JRadioButton... buttons) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        panel.setBackground(BACKGROUND_LIGHT);
        
        for (JRadioButton button : buttons) {
            button.setBackground(BACKGROUND_LIGHT);
            button.setForeground(PRIMARY_TEAL);
            button.setFont(FIELD_FONT);
            panel.add(button);
        }
        return panel;
    }

    private void styleTextField(final JTextField field) {
        field.setBackground(Color.WHITE);
        field.setBorder(BorderFactory.createLineBorder(PRIMARY_TEAL.brighter(), 1));
        field.setFont(FIELD_FONT);
        field.setPreferredSize(new Dimension(250, 35));
    }

    private void styleButton(final JButton button, final Color bgColor, final Color fgColor) {
        button.setBackground(bgColor);
        button.setForeground(fgColor);
        button.setFont(BUTTON_FONT);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(15, 30, 15, 30));
        button.setPreferredSize(new Dimension(220, 55));
    }
    
    private Integer[] getNumbers(int start, int end) {
        Integer[] numbers = new Integer[end - start + 1];
        for (int i = 0; i <= end - start; i++) {
            numbers[i] = start + i;
        }
        return numbers;
    }
    
    // --- CORRECTED DATABASE INSERTION LOGIC WITH REDIRECTION ---

    private void attemptSignUp() {
        // 1. Gather Data
        String name = nameField.getText().trim();
        String address = addressField.getText().trim();
        String email = emailField.getText().trim();
        String cardNumber = cardNumberField.getText();
        String pin = new String(pinField.getPassword());
        String confirmPin = new String(confirmPinField.getPassword());
        String initialDepositStr = initialDepositField.getText().trim();

        // 2. Data Extraction for AccountManager
        String dob = dobYear.getSelectedItem() + "-" + dobMonth.getSelectedItem() + "-" + dobDay.getSelectedItem();
        String gender = maleButton.isSelected() ? "Male" : (femaleButton.isSelected() ? "Female" : (otherButton.isSelected() ? "Other" : "")); // Added safety check
        String status = singleButton.isSelected() ? "Single" : (marriedButton.isSelected() ? "Married" : ""); // Added safety check
        double initialDeposit;

        // --- Validation ---

        // Basic Field Check (now includes validation for radio buttons selected)
        if (name.isEmpty() || address.isEmpty() || email.isEmpty() || cardNumber.isEmpty() || pin.isEmpty() || confirmPin.isEmpty() || initialDepositStr.isEmpty() 
            || gender.isEmpty() || status.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all required fields and make radio button selections.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // PIN Match, Length, and Number Checks
        if (!pin.equals(confirmPin)) {
              JOptionPane.showMessageDialog(this, "PINs do not match. Please re-enter.", "Validation Error", JOptionPane.ERROR_MESSAGE);
              return;
        }
        if (pin.length() != 4 || cardNumber.length() != 10) {
            JOptionPane.showMessageDialog(this, "Card Number must be 10 digits and PIN must be 4 digits.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Email Format Validation
        String emailRegex = "^[\\w-\\.]+@([\\w-]+\\.)+[a-zA-Z]{2,3}$";
        if (!email.matches(emailRegex)) {
            JOptionPane.showMessageDialog(this, "The email address format is invalid.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Deposit Validation
        try {
            initialDeposit = Double.parseDouble(initialDepositStr);
            if (initialDeposit <= 0) {
                JOptionPane.showMessageDialog(this, "Initial deposit must be a positive amount.", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid deposit amount.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 5. Final Database Insertion Logic - Calling the AccountManager
        if (accountManager.registerNewUser(cardNumber, pin, name, initialDeposit, dob, gender, status, address, email)) {
            
            // --- SUCCESS AND REDIRECTION LOGIC ---
            JOptionPane.showMessageDialog(this, "Sign Up Completed! Your account has been created. Please log in.", "Registration Successful", JOptionPane.INFORMATION_MESSAGE);
            
            // 1. Close the current SignUp window
            this.dispose(); 
            
            // 2. Open the Login window (ASSUMING CLASS NAME IS ATMLoginUI)
            // You must have an ATMLoginUI class defined for this to work.
            try {
                // Using reflection or a simpler constructor call:
                // If ATMLoginUI has a default constructor:
                new ATMLoginUI().setVisible(true); 
            } catch (Exception ex) {
                // If ATMLoginUI cannot be found/instantiated, log a warning
                System.err.println("Warning: Could not redirect to ATMLoginUI. Check class existence and accessibility.");
            }
            // ------------------------------------
            
        } else {
            // Failure usually means a database constraint violation (duplicate card/email/etc.)
            JOptionPane.showMessageDialog(this, "Account creation failed. Card Number or Email might already be in use. Check console for database errors.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SignUpUI::new);
    }
}