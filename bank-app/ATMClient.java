import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class ATMClient {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 5000;

    public static void main(String[] args) {
        System.out.println("--- Welcome to SecureBank ATM ---");
        
        try (
            Scanner scanner = new Scanner(System.in);
            Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))
        ) {
            // Ask user for credentials
            System.out.print("Enter Account Number: ");
            String accountNumber = scanner.nextLine();
            
            System.out.print("Enter PIN: ");
            String pin = scanner.nextLine();

            // Send credentials to BankServer
            out.println(accountNumber);
            out.println(pin);

            // Read the bank's response
            String response = in.readLine();
            if (response != null && response.startsWith("SUCCESS:")) {
                String balance = response.replace("SUCCESS: ", "");
                System.out.println("\nAuthentication Successful!");
                System.out.println("Your current balance is: $" + balance);
            } else if (response != null && response.startsWith("ERROR:")) {
                System.out.println("\nTransaction Failed: " + response.replace("ERROR: ", ""));
            } else {
                System.out.println("\nUnexpected response from banking network.");
            }

        } catch (Exception e) {
            System.err.println("Could not connect to the Banking Server: " + e.getMessage());
        }
    }
}
