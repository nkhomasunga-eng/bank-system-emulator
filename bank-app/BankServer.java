import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class BankServer {
    private static final int PORT = 5000;
    private static final String DB_URL = "jdbc:sqlite:securebank.db";

    public static void main(String[] args) {
        // Automatically builds the local database right when the server starts
        initializeDatabase();

        System.out.println("SecureBank Server starting up...");
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server is successfully listening on port " + PORT);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                new Thread(new ClientHandler(clientSocket)).start();
            }
        } catch (Exception e) {
            System.err.println("Server connection exception: " + e.getMessage());
        }
    }

    private static void initializeDatabase() {
        try {
            Class.forName("org.sqlite.JDBC");
            try (Connection conn = DriverManager.getConnection(DB_URL);
                 Statement stmt = conn.createStatement()) {
                
                stmt.execute("CREATE TABLE IF NOT EXISTS accounts (" +
                             "account_number VARCHAR PRIMARY KEY, " +
                             "pin VARCHAR, " +
                             "balance DOUBLE);");

                stmt.execute("DELETE FROM accounts;");
                stmt.execute("INSERT INTO accounts VALUES ('12345', '1111', 1500.50);");
                stmt.execute("INSERT INTO accounts VALUES ('67890', '2222', 45000.75);");
                
                System.out.println("Local database storage verified successfully.");
            }
        } catch (Exception e) {
            System.err.println("Database auto-setup notification: " + e.getMessage());
        }
    }

    private static class ClientHandler implements Runnable {
        private final Socket socket;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try (
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                Connection dbConn = DriverManager.getConnection(DB_URL)
            ) {
                String accountNumber = in.readLine();
                String pin = in.readLine();

                String query = "SELECT balance FROM accounts WHERE account_number = ? AND pin = ?";
                try (PreparedStatement pstmt = dbConn.prepareStatement(query)) {
                    pstmt.setString(1, accountNumber);
                    pstmt.setString(2, pin);

                    try (ResultSet rs = pstmt.executeQuery()) {
                        if (rs.next()) {
                            out.println("SUCCESS: " + rs.getDouble("balance"));
                        } else {
                            out.println("ERROR: Invalid account or PIN.");
                        }
                    }
                }
            } catch (Exception e) {
                System.err.println("Error processing request: " + e.getMessage());
            }
        }
    }
}
