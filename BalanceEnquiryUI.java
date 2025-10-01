import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.NumberFormat;
import java.util.Locale;

public class BalanceEnquiryUI extends JFrame {

    private JButton backButton;

    public BalanceEnquiryUI() {
        // --- Frame Setup ---
        setTitle("Balance Enquiry");
        setSize(700,500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // --- Main Content Panel with Background Image ---
        JPanel contentPane = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                ImageIcon atmIcon = new ImageIcon(getClass().getResource("atm.png"));
                if (atmIcon.getImageLoadStatus() == MediaTracker.COMPLETE) {
                    Image image = atmIcon.getImage();
                    g.drawImage(image, 0, 0, getWidth(), getHeight(), this);
                } else {
                    g.setColor(new Color(44, 62, 80));
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        contentPane.setLayout(new GridBagLayout());
        this.setContentPane(contentPane);

        // --- Create a panel to hold and center the UI components ---
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new GridBagLayout());
        centerPanel.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        // --- Title Label ---
        JLabel titleLabel = new JLabel("Your Account Balance");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.black);
        centerPanel.add(titleLabel, gbc);

        // --- Placeholder Balance Value ---
        double currentBalance = 15450.75; // This is a placeholder value
      Locale indianLocale = Locale.of("en", "IN");
NumberFormat formatter = NumberFormat.getCurrencyInstance(indianLocale); // Use Indian Rupee format
        String formattedBalance = formatter.format(currentBalance);

        JLabel balanceLabel = new JLabel("Current Balance: " + formattedBalance);
        balanceLabel.setFont(new Font("Arial", Font.BOLD, 20));
        balanceLabel.setForeground(Color.black); // White color
        gbc.gridy = 1;
        centerPanel.add(balanceLabel, gbc);

        // --- Back Button ---
        backButton = new JButton("Back");
        styleButton(backButton, new Color(231, 76, 60));
        gbc.gridy = 2;
        gbc.insets = new Insets(30, 10, 10, 10);
        centerPanel.add(backButton, gbc);

        // --- Add the centered panel to the main content pane ---
        GridBagConstraints mainGBC = new GridBagConstraints();
        mainGBC.anchor = GridBagConstraints.CENTER;
        mainGBC.weightx = 1.0;
        mainGBC.weighty = 1.0;
        contentPane.add(centerPanel, mainGBC);

        // --- Action Listener ---
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose(); // Close the balance enquiry window
            }
        });

        setVisible(true);
    }

    private void styleButton(JButton button, Color bgColor) {
        button.setBackground(bgColor);
        button.setForeground(Color.black);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setPreferredSize(new Dimension(100, 40));
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } // NEW CODE (Prints a simple error message to the console)
catch (Exception e) {
    System.err.println("An unexpected error occurred: " + e.getMessage());
}
        SwingUtilities.invokeLater(BalanceEnquiryUI::new);
    }
}
