import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;

public class MiniStatementUI extends JFrame {

    private final String cardNumber;
    
    public MiniStatementUI(String cardNumber) {
        this.cardNumber = cardNumber;
        
        setTitle("Mini Statement - Last 10 Transactions");
        setSize(700, 450); 
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        
        // --- Setup Table Model and JTable ---
        String[] columnNames = {"Date/Time", "Transaction Type", "Amount (₹)"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable statementTable = new JTable(tableModel);
        
        // --- Fetch Data and Populate Table ---
        fetchStatementData(tableModel);
        
        // --- UI Setup ---
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(240, 240, 240));

        // Title
        JLabel titleLabel = new JLabel("Mini Statement for Card: " + cardNumber, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        add(titleLabel, BorderLayout.NORTH);
        
        // Table in a ScrollPane
        JScrollPane scrollPane = new JScrollPane(statementTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
        add(scrollPane, BorderLayout.CENTER);
        
        // Back button
        JButton backButton = new JButton("Back");
        styleButton(backButton, new Color(52, 152, 219), Color.WHITE);
        
        backButton.addActionListener(e -> dispose());
        
        JPanel southPanel = new JPanel();
        southPanel.setBackground(new Color(240, 240, 240));
        southPanel.add(backButton);
        add(southPanel, BorderLayout.SOUTH);

        setVisible(true);
    }
    
    private void fetchStatementData(DefaultTableModel model) {
        // FIX 1: Changed 'transaction_date' to the correct 'transaction_time'
        String query = "SELECT transaction_time, type, amount FROM transactions WHERE card_number = ? ORDER BY transaction_time DESC LIMIT 10"; 
        
        // Use Locale.forLanguageTag("en-IN") for explicit Indian Rupee formatting (₹)
        NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(Locale.of("en", "IN"));

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, cardNumber);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                Object[] row = new Object[3];
                
                // FIX 2: Changed retrieval from 'transaction_date' to 'transaction_time'
                row[0] = rs.getTimestamp("transaction_time").toString().substring(0, 16); 
                
                row[1] = rs.getString("type");
                row[2] = currencyFormatter.format(rs.getDouble("amount"));
                model.addRow(row);
            }
            
            if (model.getRowCount() == 0) {
                // If the user has transactions but the table model is cleared before use (which it shouldn't be here)
                // This message provides better user feedback than the generic error.
                model.addRow(new Object[]{"", "No Transactions Found", ""});
            }
            
        } catch (SQLException e) {
            // This error handler is what the user sees when things go wrong.
            // We print the stack trace for debugging in the console:
            System.err.println("SQL Error in MiniStatementUI: " + e.getMessage());
            e.printStackTrace();
            
            // And show the user a helpful error message:
            JOptionPane.showMessageDialog(this, "Error fetching statement data. Please check console for details.", "Database Error", JOptionPane.ERROR_MESSAGE);
            model.addRow(new Object[]{"ERROR", "Failed to load data", "---"});
        }
    }

    private void styleButton(JButton button, Color bgColor,  Color fgColor) {
        button.setBackground(bgColor);
        button.setForeground(Color.BLACK);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setPreferredSize(new Dimension(150, 40));
    }
}