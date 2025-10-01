import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

// Reverted to JDialog for better window management over the main ATM frame
public class ServiceRequestUI extends JDialog {

    private final String cardNumber; // CRITICAL: To link the request to the account
    private final AccountManager accountManager = new AccountManager(); // Assuming AccountManager is in scope
    
    private JComboBox<String> serviceDropdown;
    private JButton submitButton, backButton;

    // Defined the requested service options
    private static final String[] SERVICES = {
        "Card Replacement",
        "Block Debit/Credit Card",
        "Annual Statement Request",
        "Cheque Book Request",
        "Account Statement Request",
        "International Transfer Request"
    };

    // The constructor must accept the parent ATM frame and the card number
    public ServiceRequestUI(JFrame parent, String cardNumber) {
        super(parent, "Service Requests", true); // Set as a modal dialog
        this.cardNumber = cardNumber;
        
        // --- Frame Setup ---
        setSize(600, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(parent);
        
        // --- Color Definitions (Simplifying the image background for stability) ---
        final Color DARK_BG = new Color(0, 0, 51); // Dark Blue Background
        final Color LIGHT_TEXT = Color.WHITE;
        final Color SUCCESS_COLOR = new Color(46, 204, 113);
        final Color CANCEL_COLOR = new Color(231, 76, 60);

        // --- Main Content Panel ---
        // Using a simple color background as image loading can be unreliable
        JPanel contentPane = new JPanel(new GridBagLayout());
        contentPane.setBackground(DARK_BG); 
        this.setContentPane(contentPane);

        // --- Center Panel to hold UI components ---
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false); // To let the dark blue background show through

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // --- Title Label ---
        JLabel titleLabel = new JLabel("Please Select a Service");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 26));
        titleLabel.setForeground(LIGHT_TEXT);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        centerPanel.add(titleLabel, gbc);

        // --- Service Dropdown Label ---
        JLabel dropdownLabel = new JLabel("Select Service:");
        dropdownLabel.setFont(new Font("Arial", Font.BOLD, 18));
        dropdownLabel.setForeground(LIGHT_TEXT);
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.EAST;
        centerPanel.add(dropdownLabel, gbc);

        // --- Service Dropdown List ---
        serviceDropdown = new JComboBox<>(SERVICES);
        styleDropdown(serviceDropdown);
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        centerPanel.add(serviceDropdown, gbc);

        // --- Buttons Panel ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 0));
        buttonPanel.setOpaque(false);

        submitButton = new JButton("Submit");
        styleButton(submitButton, SUCCESS_COLOR, Color.BLACK);
        
        backButton = new JButton("Back");
        styleButton(backButton, CANCEL_COLOR, Color.WHITE); // White text for Back button

        buttonPanel.add(submitButton);
        buttonPanel.add(backButton);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.weighty = 1.0;
        centerPanel.add(buttonPanel, gbc);

        // --- Add the centered panel to the main content pane ---
        GridBagConstraints mainGBC = new GridBagConstraints();
        mainGBC.anchor = GridBagConstraints.CENTER;
        mainGBC.weightx = 1.0;
        mainGBC.weighty = 1.0;
        contentPane.add(centerPanel, mainGBC);

        // --- Action Listeners (Database Integration) ---
        submitButton.addActionListener(e -> handleSubmit());
        backButton.addActionListener(e -> dispose());

        setVisible(true);
    }
    
    // =========================================================================
    // DATABASE INTEGRATION METHOD
    // =========================================================================
    private void handleSubmit() {
        String selectedService = (String) serviceDropdown.getSelectedItem();
        
        // **CRITICAL: Call the AccountManager method to log the request**
        // We use the selected service as both the requestType and the details (for simplicity)
        boolean success = accountManager.logServiceRequest(this.cardNumber, selectedService, selectedService + " initiated by user.");
        
        if (success) {
            JOptionPane.showMessageDialog(this, 
                "Request for '" + selectedService + "' submitted successfully! We will contact you.", 
                "Request Confirmation", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, 
                "Failed to submit request. Please try again later.", 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
        
        dispose(); // Close the window after action
    }

    // =========================================================================
    // STYLING METHODS
    // =========================================================================

    private void styleDropdown(JComboBox<String> dropdown) {
        dropdown.setFont(new Font("Arial", Font.BOLD, 16));
        dropdown.setBackground(Color.WHITE); 
        dropdown.setForeground(new Color(44, 62, 80)); 
        dropdown.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 2));
        dropdown.setPreferredSize(new Dimension(280, 45));
    }

    private void styleButton(JButton button, Color bgColor, Color fgColor) {
        button.setBackground(bgColor);
        button.setForeground(Color.black);
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(12, 25, 12, 25));
        button.setPreferredSize(new Dimension(140, 50));
    }
}