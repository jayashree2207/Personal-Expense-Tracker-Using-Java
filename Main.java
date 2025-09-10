import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Personal Expense Tracker
 * Features:
 *  - Add income
 *  - Add expense (with category)
 *  - View all transactions
 *  - Generate monthly report (income, expenses, savings)
 *  - Data persistence in CSV file
 *
 * This project demonstrates:
 *  - Core Java (Collections, OOP, File I/O)
 *  - Separation of concerns (Transaction model + Service layer + Main CLI)
 *  - Resume-friendly design (secure, real-world use case)
 */
public class ExpenseTracker {

    // File for saving transactions
    private static final String DATA_FILE = "transactions.csv";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // Transaction model (inner class for simplicity)
    static class Transaction {
        LocalDate date;
        String type; // "INCOME" or "EXPENSE"
        String category;
        double amount;
        String note;

        public Transaction(LocalDate date, String type, String category, double amount, String note) {
            this.date = date;
            this.type = type;
            this.category = category;
            this.amount = amount;
            this.note = note;
        }

        @Override
        public String toString() {
            return date + " | " + type + " | " + category + " | " + amount + " | " + note;
        }

        // Convert to CSV row
        public String toCSV() {
            return date + "," + type + "," + category + "," + amount + "," + note;
        }

        // Parse from CSV row
        public static Transaction fromCSV(String line) {
            String[] parts = line.split(",");
            LocalDate date = LocalDate.parse(parts[0]);
            return new Transaction(date, parts[1], parts[2], Double.parseDouble(parts[3]), parts[4]);
        }
    }

    // Service class
    static class TrackerService {
        private List<Transaction> transactions = new ArrayList<>();

        public void loadData() {
            File file = new File(DATA_FILE);
            if (!file.exists()) return;

            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null) {
                    transactions.add(Transaction.fromCSV(line));
                }
            } catch (IOException e) {
                System.err.println("❌ Failed to load data: " + e.getMessage());
            }
        }

        public void saveData() {
            try (PrintWriter pw = new PrintWriter(new FileWriter(DATA_FILE))) {
                for (Transaction t : transactions) {
                    pw.println(t.toCSV());
                }
            } catch (IOException e) {
                System.err.println("❌ Failed to save data: " + e.getMessage());
            }
        }

        public void addTransaction(Transaction t) {
            transactions.add(t);
            saveData();
        }

        public void listTransactions() {
            if (transactions.isEmpty()) {
                System.out.println("No transactions yet.");
                return;
            }
            System.out.println("\n--- All Transactions ---");
            transactions.forEach(System.out::println);
        }

        public void generateMonthlyReport(int year, int month) {
            double income = 0, expense = 0;
            for (Transaction t : transactions) {
                if (t.date.getYear() == year && t.date.getMonthValue() == month) {
                    if (t.type.equals("INCOME")) income += t.amount;
                    else expense += t.amount;
                }
            }
            double savings = income - expense;
            System.out.println("\n--- Report for " + year + "-" + String.format("%02d", month) + " ---");
            System.out.println("Total Income : " + income);
            System.out.println("Total Expense: " + expense);
            System.out.println("Net Savings  : " + savings);
        }
    }

    // CLI interface
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        TrackerService service = new TrackerService();
        service.loadData();

        while (true) {
            System.out.println("\n=== 💰 Personal Expense Tracker ===");
            System.out.println("1. Add Income");
            System.out.println("2. Add Expense");
            System.out.println("3. View All Transactions");
            System.out.println("4. Generate Monthly Report");
            System.out.println("5. Exit");
            System.out.print("Choose option: ");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    System.out.print("Enter amount: ");
                    double incomeAmt = sc.nextDouble();
                    sc.nextLine();
                    System.out.print("Enter note: ");
                    String incomeNote = sc.nextLine();
                    service.addTransaction(new Transaction(LocalDate.now(), "INCOME", "General", incomeAmt, incomeNote));
                    System.out.println("✅ Income added!");
                    break;

                case 2:
                    System.out.print("Enter amount: ");
                    double expenseAmt = sc.nextDouble();
                    sc.nextLine();
                    System.out.print("Enter category (Food/Transport/Shopping/etc.): ");
                    String category = sc.nextLine();
                    System.out.print("Enter note: ");
                    String expenseNote = sc.nextLine();
                    service.addTransaction(new Transaction(LocalDate.now(), "EXPENSE", category, expenseAmt, expenseNote));
                    System.out.println("✅ Expense added!");
                    break;

                case 3:
                    service.listTransactions();
                    break;

                case 4:
                    System.out.print("Enter year (yyyy): ");
                    int year = sc.nextInt();
                    System.out.print("Enter month (1-12): ");
                    int month = sc.nextInt();
                    service.generateMonthlyReport(year, month);
                    break;

                case 5:
                    System.out.println("👋 Goodbye!");
                    sc.close();
                    return;

                default:
                    System.out.println("❌ Invalid choice!");
            }
        }
    }
}
