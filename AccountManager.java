import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp; 
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

// Assumes 'DBConnection' class exists and has static methods getConnection() and closeConnection(Connection conn)

public class AccountManager {

    // Constants for Lockout Logic
    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final long LOCKOUT_DURATION_MINUTES = 10; 

    // =========================================================================
    // CORE ACCOUNT METHODS (Login, Balance, PinChange)
    // =========================================================================

    public boolean validateLogin(String cardNumber, String pin) {
        // Updated query to fetch failure tracking columns
        String selectQuery = "SELECT pin, failed_attempts, lockout_until FROM card_info WHERE card_number = ?";
        String updateFailureQuery = "UPDATE card_info SET failed_attempts = failed_attempts + 1, lockout_until = ? WHERE card_number = ?";
        String resetQuery = "UPDATE card_info SET failed_attempts = 0, lockout_until = NULL WHERE card_number = ?";

        Connection conn = null;
        boolean loginSuccessful = false;
        String dbPin = null;
        int failedAttempts = 0;
        Timestamp lockoutUntil = null;

        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); // Start transaction for atomicity

            // --- 1. CHECK LOCKOUT STATUS & RETRIEVE INFO ---
            try (PreparedStatement ps = conn.prepareStatement(selectQuery)) {
                ps.setString(1, cardNumber);
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    dbPin = rs.getString("pin"); 
                    failedAttempts = rs.getInt("failed_attempts");
                    lockoutUntil = rs.getTimestamp("lockout_until");
                }
            }

            // Card Number not found
            if (dbPin == null) {
                System.out.println("Login Failed: Invalid Card Number.");
                conn.commit();
                return false;
            }

            // --- 2. CHECK LOCKOUT TIME ---
            if (lockoutUntil != null && lockoutUntil.after(Timestamp.valueOf(LocalDateTime.now()))) {
                LocalDateTime unlockTime = lockoutUntil.toLocalDateTime();
                // Calculate minutes remaining
                long minutesLeft = ChronoUnit.MINUTES.between(LocalDateTime.now(), unlockTime) + 1; 
                System.out.printf("Login Blocked: Too many failed attempts. Try again in approximately %d minutes.%n", minutesLeft);
                conn.commit();
                return false;
            }

            // --- 3. VALIDATE PIN ---
            if (dbPin.equals(pin)) {
                // *** SUCCESSFUL LOGIN ***
                if (isCardActive(cardNumber, conn)) { 
                    loginSuccessful = true;
                    
                    // Reset failure counter and lockout time
                    if (failedAttempts > 0 || lockoutUntil != null) {
                        try (PreparedStatement resetPs = conn.prepareStatement(resetQuery)) {
                            resetPs.setString(1, cardNumber);
                            resetPs.executeUpdate();
                        }
                    }
                } else {
                    System.out.println("Login Failed: Card is inactive or blocked.");
                }
                
            } else {
                // *** FAILED LOGIN ***
                System.out.println("Login Failed: Invalid PIN.");

                failedAttempts++; 
                Timestamp newLockoutTime = null;

                if (failedAttempts >= MAX_FAILED_ATTEMPTS) {
                    // Lock the user out for 10 minutes
                    newLockoutTime = Timestamp.valueOf(LocalDateTime.now().plusMinutes(LOCKOUT_DURATION_MINUTES));
                    System.out.printf("CRITICAL: Card locked for %d minutes due to %d failed attempts.%n", LOCKOUT_DURATION_MINUTES, MAX_FAILED_ATTEMPTS);
                }
                
                // Update the database with the new failed_attempts count and lockout time
                try (PreparedStatement updatePs = conn.prepareStatement(updateFailureQuery)) {
                    updatePs.setTimestamp(1, newLockoutTime); // NULL or the new lockout time
                    updatePs.setString(2, cardNumber);
                    updatePs.executeUpdate();
                }
            }

            conn.commit();
            
        } catch (SQLException e) {
            e.printStackTrace();
            try { if (conn != null) conn.rollback(); } catch (SQLException rollbackEx) { rollbackEx.printStackTrace(); }
            
        } finally {
            // Log attempt is outside the main transaction commit, which is fine for logging
            logLoginAttempt(cardNumber, loginSuccessful); 
            DBConnection.closeConnection(conn);
        }
        return loginSuccessful;
    }

    public double getBalance(String cardNumber) {
        // Joins card_info and accounts via account_id to get balance
        String query = "SELECT a.balance FROM accounts a JOIN card_info ci ON a.account_id = ci.account_id WHERE ci.card_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, cardNumber);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble("balance");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1; // Error or account not found
    }

    public boolean pinChange(String cardNumber, String oldPin, String newPin) {
        // Updates PIN in the 'card_info' table
        String checkPinQuery = "SELECT pin FROM card_info WHERE card_number = ?";
        String updatePinQuery = "UPDATE card_info SET pin = ? WHERE card_number = ? AND pin = ?"; 
        Connection conn = null;

        try {
            conn = DBConnection.getConnection();
            // 1. Check if the old PIN is correct
            try (PreparedStatement checkPs = conn.prepareStatement(checkPinQuery)) {
                checkPs.setString(1, cardNumber);
                ResultSet rs = checkPs.executeQuery();
                if (!rs.next() || !rs.getString("pin").equals(oldPin)) {
                    System.out.println("PIN change failed: Old PIN is incorrect.");
                    return false; 
                }
            }
            // 2. Update the PIN
            try (PreparedStatement updatePs = conn.prepareStatement(updatePinQuery)) {
                updatePs.setString(1, newPin);
                updatePs.setString(2, cardNumber);
                updatePs.setString(3, oldPin); 
                return updatePs.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    // -------------------------------------------------------------------------
    // TRANSACTION METHODS 
    // -------------------------------------------------------------------------

    public boolean deposit(String cardNumber, double amount) {
        if (amount <= 0) return false;
        
        String updateQuery = "UPDATE accounts a JOIN card_info ci ON a.account_id = ci.account_id SET a.balance = a.balance + ? WHERE ci.card_number = ?";
        String logQuery = "INSERT INTO transactions (card_number, type, amount) VALUES (?, 'Deposit', ?)";
        Connection conn = null;
        
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); 
            
            // 1. Update balance
            try (PreparedStatement updatePs = conn.prepareStatement(updateQuery)) {
                updatePs.setDouble(1, amount);
                updatePs.setString(2, cardNumber);
                if (updatePs.executeUpdate() == 0) {
                     throw new SQLException("Deposit failed: Card number not linked to any account or invalid.");
                }
            }
            
            // 2. Log transaction
            try (PreparedStatement logPs = conn.prepareStatement(logQuery)) {
                logPs.setString(1, cardNumber);
                logPs.setDouble(2, amount);
                logPs.executeUpdate();
            }
            
            conn.commit();
            return true;
            
        } catch (SQLException e) {
            System.err.println("Deposit SQL Error: " + e.getMessage());
            e.printStackTrace();
            try { if (conn != null) conn.rollback(); } catch (SQLException rollbackEx) { rollbackEx.printStackTrace(); }
            return false;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    public boolean withdraw(String cardNumber, double amount) {
        if (amount <= 0) return false;
        
        double currentBalance = getBalance(cardNumber);
        if (currentBalance < amount) return false; 

        Connection checkConn = null;
        try {
            checkConn = DBConnection.getConnection();
            if (!isCardActive(cardNumber, checkConn)) {
                System.out.println("Withdrawal blocked: Card is inactive.");
                return false;
            }
            double dailyLimit = getDailyWithdrawalLimit(cardNumber, checkConn);
            if (amount > dailyLimit) {
                System.out.println("Withdrawal blocked: Amount exceeds daily limit of " + dailyLimit);
                return false; 
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBConnection.closeConnection(checkConn);
        }

        // --- Execute Transaction ---
        String updateQuery = "UPDATE accounts a JOIN card_info ci ON a.account_id = ci.account_id SET a.balance = a.balance - ? WHERE ci.card_number = ?";
        String logQuery = "INSERT INTO transactions (card_number, type, amount) VALUES (?, 'Withdrawal', ?)";
        Connection conn = null;
        
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); 
            
            // 1. Update balance
            try (PreparedStatement updatePs = conn.prepareStatement(updateQuery)) {
                updatePs.setDouble(1, amount);
                updatePs.setString(2, cardNumber);
                if (updatePs.executeUpdate() == 0) {
                     throw new SQLException("Withdrawal failed: Card number not linked to any account or invalid.");
                }
            }
            
            // 2. Log transaction
            try (PreparedStatement logPs = conn.prepareStatement(logQuery)) {
                logPs.setString(1, cardNumber);
                logPs.setDouble(2, amount);
                logPs.executeUpdate();
            }
            
            conn.commit();
            return true;
            
        } catch (SQLException e) {
            System.err.println("Withdrawal SQL Error: " + e.getMessage());
            e.printStackTrace();
            try { if (conn != null) conn.rollback(); } catch (SQLException rollbackEx) { rollbackEx.printStackTrace(); }
            return false;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }
    
    // =========================================================================
    // REGISTRATION METHOD (Corrected: No last_name, No phone_number)
    // =========================================================================
    
    public boolean registerNewUser(String cardNumber, String pin, String fullName, double initialDeposit, 
                                     String dob, String gender, String status, String address, String email) {
        
        // Use the entire fullName for 'first_name' column
        String firstName = fullName.trim(); 
        
        java.sql.Date sqlDob;
        try {
            sqlDob = Date.valueOf(dob);
        } catch (IllegalArgumentException e) {
            System.err.println("Registration failed: Invalid Date of Birth format (must be YYYY-MM-DD).");
            return false; 
        }
        
        // Corrected Query: 'last_name' is removed (6 columns now)
        String userQuery = "INSERT INTO users (first_name, dob, gender, marital_status, address, email) VALUES (?, ?, ?, ?, ?, ?)";
        
        String accountQuery = "INSERT INTO accounts (user_id, balance) VALUES (?, ?)"; 
        String cardInfoQuery = "INSERT INTO card_info (card_number, pin, account_id, is_active, daily_withdrawal_limit, expiry_date) VALUES (?, ?, ?, TRUE, 100000.00, ?)";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); 

            // 1. Insert into USERS table and get user_id
            long userId = -1;
            try (PreparedStatement psUser = conn.prepareStatement(userQuery, Statement.RETURN_GENERATED_KEYS)) {
                
                // CORRECTED BINDINGS (6 parameters for userQuery):
                psUser.setString(1, firstName); // Maps to first_name
                psUser.setDate(2, sqlDob);      // Maps to dob
                psUser.setString(3, gender);    // Maps to gender
                psUser.setString(4, status);    // Maps to marital_status
                psUser.setString(5, address);   // Maps to address
                psUser.setString(6, email);     // Maps to email
                
                psUser.executeUpdate();
                
                try (ResultSet rs = psUser.getGeneratedKeys()) {
                    if (rs.next()) userId = rs.getLong(1);
                }
            }
            if (userId == -1) throw new SQLException("Failed to retrieve user_id during registration.");

            // 2. Insert into ACCOUNTS table and get account_id
            long accountId = -1;
            try (PreparedStatement psAccount = conn.prepareStatement(accountQuery, Statement.RETURN_GENERATED_KEYS)) {
                psAccount.setLong(1, userId);
                psAccount.setDouble(2, initialDeposit);
                psAccount.executeUpdate();
                
                try (ResultSet rs = psAccount.getGeneratedKeys()) {
                    if (rs.next()) accountId = rs.getLong(1);
                }
            }
            if (accountId == -1) throw new SQLException("Failed to retrieve account_id during registration.");

            // 3. Insert into CARD_INFO table
            Date futureExpiryDate = Date.valueOf(LocalDate.now().plusYears(5)); 
            try (PreparedStatement psCard = conn.prepareStatement(cardInfoQuery)) {
                psCard.setString(1, cardNumber);
                psCard.setString(2, pin);
                psCard.setLong(3, accountId); 
                psCard.setDate(4, futureExpiryDate);
                psCard.executeUpdate();
            }

            conn.commit(); 
            return true;

        } catch (SQLException e) {
            // Rollback if any step failed
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException rollbackEx) { rollbackEx.printStackTrace(); }
            }
            
            System.err.println("SQL Exception Code: " + e.getErrorCode());
            System.err.println("SQL Error Message (Rollback triggered): " + e.getMessage());

            if (e.getErrorCode() == 1062) { 
                 System.err.println("Registration failed: Card Number or Email already in use (Error Code 1062).");
            }
            return false;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }
    
    // =========================================================================
    // HELPER AND LOGGING METHODS (Corrected: No ip_address, No FK Checks)
    // =========================================================================
    
    /**
     * Checks if a card is currently locked out and returns the minutes remaining.
     * This method is essential for the UI to disable the login button.
     * @param cardNumber The card number to check.
     * @return Minutes remaining in lockout, or 0 if the card is not locked or lookup fails.
     */
    public long getLockoutTimeRemaining(String cardNumber) {
        String selectQuery = "SELECT lockout_until FROM card_info WHERE card_number = ?";
        Connection conn = null;
        Timestamp lockoutUntil = null;

        try {
            conn = DBConnection.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(selectQuery)) {
                ps.setString(1, cardNumber);
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    lockoutUntil = rs.getTimestamp("lockout_until");
                }
            }

            if (lockoutUntil != null && lockoutUntil.after(Timestamp.valueOf(LocalDateTime.now()))) {
                // Card is locked. Calculate and return time remaining.
                LocalDateTime unlockTime = lockoutUntil.toLocalDateTime();
                // We add 1 minute to round up to the next full minute
                return ChronoUnit.MINUTES.between(LocalDateTime.now(), unlockTime) + 1; 
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.closeConnection(conn);
        }
        
        // Return 0 if not locked or card not found
        return 0; 
    }

    public void logLoginAttempt(String cardNumber, boolean success) {
        // Corrected Query: ip_address column removed
        String query = "INSERT INTO login_attempts (card_number, login_time, success) VALUES (?, ?, ?)";
        
        Connection conn = null;
        Timestamp currentTimestamp = new Timestamp(System.currentTimeMillis());

        try {
            conn = DBConnection.getConnection();
            
            try (PreparedStatement ps = conn.prepareStatement(query)) {
                ps.setString(1, cardNumber);
                ps.setTimestamp(2, currentTimestamp); 
                ps.setBoolean(3, success); 
                
                int rowsAffected = ps.executeUpdate();
                if (rowsAffected > 0) {
                     System.out.println("Login attempt logged successfully for card: " + cardNumber + " (Success: " + success + ")");
                } else {
                     System.err.println("CRITICAL: Failed to insert login attempt, no rows affected.");
                }
            }
        } catch (SQLException e) {
            System.err.println("CRITICAL: Failed to log login attempt. SQL Error: " + e.getMessage());
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    public boolean logServiceRequest(String cardNumber, String requestType, String details) {
        // Query remains the same, assuming service_requests has no timestamp column
        String query = "INSERT INTO service_requests (card_number, request_type, details) VALUES (?, ?, ?)";
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            
            try (PreparedStatement ps = conn.prepareStatement(query)) {
                ps.setString(1, cardNumber);
                ps.setString(2, requestType);
                ps.setString(3, details);
                
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Failed to log service request. SQL Error: " + e.getMessage());
            return false;
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    private double getDailyWithdrawalLimit(String cardNumber, Connection existingConn) throws SQLException {
        // Helper to retrieve the daily limit using an existing connection
        String query = "SELECT daily_withdrawal_limit FROM card_info WHERE card_number = ?";
        try (PreparedStatement ps = existingConn.prepareStatement(query)) {
            ps.setString(1, cardNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble("daily_withdrawal_limit");
            }
        }
        return 0.00; 
    }
    
    private boolean isCardActive(String cardNumber, Connection existingConn) throws SQLException {
        String query = "SELECT is_active FROM card_info WHERE card_number = ?";
        try (PreparedStatement ps = existingConn.prepareStatement(query)) {
            ps.setString(1, cardNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getBoolean("is_active");
            }
        }
        return false; 
    }
}