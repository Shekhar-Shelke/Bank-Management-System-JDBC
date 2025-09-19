import java.sql.*;
import java.util.*;

public class BankApplication {
    private static final String url = "jdbc:mysql://localhost:3306/BankDB";
    private static final String Username = "root";
    private static final String Password = "Jaya@21#";

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        try (Connection con = DriverManager.getConnection(url, Username, Password)) {
            Class.forName("com.mysql.cj.jdbc.Driver");

            while (true) {
                System.out.println("\n====== BANK MANAGEMENT SYSTEM ======");
                System.out.println("1. Create Account");
                System.out.println("2. View Accounts");
                System.out.println("3. Deposit Money");
                System.out.println("4. Withdraw Money");
                System.out.println("5. Delete Account");
                System.out.println("6. Exit");
                System.out.print("Enter choice: ");
                int choice = sc.nextInt();

                switch (choice) {
                    case 1:
                        sc.nextLine(); // consume newline
                        System.out.print("Enter Name: ");
                        String name = sc.nextLine();
                        System.out.print("Enter Balance: ");
                        double bal = sc.nextDouble();

                        String insertQuery = "INSERT INTO Accounts(name, balance) VALUES (?, ?)";
                        try (PreparedStatement ps = con.prepareStatement(insertQuery, Statement.RETURN_GENERATED_KEYS)) {
                            ps.setString(1, name);
                            ps.setDouble(2, bal);
                            ps.executeUpdate();

                            // Get generated account number
                            ResultSet rs = ps.getGeneratedKeys();
                            if (rs.next()) {
                                int newAccNo = rs.getInt(1);
                                System.out.println("Account Created Successfully! Account No: " + newAccNo);
                            }
                        }
                        break;

                    case 2:
                        String selectQuery = "SELECT * FROM Accounts";
                        try (Statement stmt = con.createStatement();
                             ResultSet rs = stmt.executeQuery(selectQuery)) {
                            System.out.println("\n--- Account Details ---");
                            while (rs.next()) {
                                System.out.println("Acc No: " + rs.getInt("accNo") +
                                        " | Name: " + rs.getString("name") +
                                        " | Balance: " + rs.getDouble("balance"));
                            }
                        }
                        break;

                    case 3:
                        System.out.print("Enter Account No: ");
                        int accDeposit = sc.nextInt();
                        System.out.print("Enter Amount to Deposit: ");
                        double amtDeposit = sc.nextDouble();

                        String depositQuery = "UPDATE Accounts SET balance = balance + ? WHERE accNo = ?";
                        try (PreparedStatement ps = con.prepareStatement(depositQuery)) {
                            ps.setDouble(1, amtDeposit);
                            ps.setInt(2, accDeposit);
                            int rows = ps.executeUpdate();
                            if (rows > 0)
                                System.out.println("Money Deposited Successfully!");
                            else
                                System.out.println("Account Not Found!");
                        }
                        break;

                    case 4:
                        System.out.print("Enter Account No: ");
                        int accWithdraw = sc.nextInt();
                        System.out.print("Enter Amount to Withdraw: ");
                        double amtWithdraw = sc.nextDouble();

                        String checkBalance = "SELECT balance FROM Accounts WHERE accNo = ?";
                        try (PreparedStatement psCheck = con.prepareStatement(checkBalance)) {
                            psCheck.setInt(1, accWithdraw);
                            ResultSet rs = psCheck.executeQuery();
                            if (rs.next()) {
                                double currentBal = rs.getDouble("balance");
                                if (currentBal >= amtWithdraw) {
                                    String withdrawQuery = "UPDATE Accounts SET balance = balance - ? WHERE accNo = ?";
                                    try (PreparedStatement ps = con.prepareStatement(withdrawQuery)) {
                                        ps.setDouble(1, amtWithdraw);
                                        ps.setInt(2, accWithdraw);
                                        ps.executeUpdate();
                                        System.out.println("Withdrawal Successful!");
                                    }
                                } else {
                                    System.out.println("Insufficient Balance!");
                                }
                            } else {
                                System.out.println("Account Not Found!");
                            }
                        }
                        break;

                    case 5:
                        System.out.print("Enter Account No to Delete: ");
                        int accDelete = sc.nextInt();

                        String deleteQuery = "DELETE FROM Accounts WHERE accNo = ?";
                        try (PreparedStatement ps = con.prepareStatement(deleteQuery)) {
                            ps.setInt(1, accDelete);
                            int rows = ps.executeUpdate();
                            if (rows > 0)
                                System.out.println("Account Deleted Successfully!");
                            else
                                System.out.println("Account Not Found!");
                        }
                        break;

                    case 6:
                        System.out.println("Thank you! Exiting...");
                        sc.close();
                        System.exit(0);
                        break;

                    default:
                        System.out.println("Invalid Choice, Try Again!");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}