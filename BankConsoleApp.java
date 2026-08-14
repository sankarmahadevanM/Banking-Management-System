import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Scanner;

class Transaction {
    String type;      
    double amount;
    boolean success;
    String remark;     

    Transaction(String type, double amount, boolean success, String remark) {
        this.type = type;
        this.amount = amount;
        this.success = success;
        this.remark = remark;
    }

    @Override
    public String toString() {
        String status = success ? "SUCCESS" : "FAILED";
        return type + " | Amount: " + amount + " | " + status
                + (remark.isEmpty() ? "" : " (" + remark + ")");
    }
}

class Account {
    int id;
    String name;
    double balance;
    List<Transaction> statement = new ArrayList<>();

    Account(int id, String name) {
        this.id = id;
        this.name = name;
        this.balance = 0;
    }

    void addTransaction(String type, double amount, boolean success, String remark) {
        statement.add(new Transaction(type, amount, success, remark));
    }
}

class AccountNotFoundException extends Exception {
}

class InsufficientFundsException extends Exception {
}

public class BankConsoleApp {
    static HashMap<Integer, Account> accounts = new HashMap<>();
    static int nextId = 1;

    static int createAccount(String name) {
        Account account = new Account(nextId, name);
        accounts.put(nextId, account);
        return nextId++;
    }

    static void deposit(int id, double amount) throws AccountNotFoundException {
        if (!accounts.containsKey(id)) {
            throw new AccountNotFoundException();
        }
        Account account = accounts.get(id);
        account.balance += amount;
        account.addTransaction("DEPOSIT", amount, true, "");
    }

    static void withdraw(int id, double amount)
            throws AccountNotFoundException, InsufficientFundsException {
        if (!accounts.containsKey(id)) {
            throw new AccountNotFoundException();
        }
        Account account = accounts.get(id);
        if (account.balance < amount) {
           
            account.addTransaction("WITHDRAW", amount, false, "Insufficient balance");
            throw new InsufficientFundsException();
        }
        account.balance -= amount;
        account.addTransaction("WITHDRAW", amount, true, "");
    }

    static void transfer(int fromId, int toId, double amount)
            throws AccountNotFoundException, InsufficientFundsException {
        if (!accounts.containsKey(fromId) || !accounts.containsKey(toId)) {
            throw new AccountNotFoundException();
        }
        Account from = accounts.get(fromId);
        Account to = accounts.get(toId);

        if (fromId == toId) {
            System.out.println("Cannot transfer to the same account");
            return;
        }

        if (from.balance < amount) {
            
            from.addTransaction("TRANSFER OUT to A/C " + toId, amount, false, "Insufficient balance");
            throw new InsufficientFundsException();
        }

        from.balance -= amount;
        to.balance += amount;
        from.addTransaction("TRANSFER OUT to A/C " + toId, amount, true, "");
        to.addTransaction("TRANSFER IN from A/C " + fromId, amount, true, "");
    }

    static double getBalance(int id) throws AccountNotFoundException {
        if (!accounts.containsKey(id)) {
            throw new AccountNotFoundException();
        }
        return accounts.get(id).balance;
    }

    static void printMiniStatement(int id) throws AccountNotFoundException {
        if (!accounts.containsKey(id)) {
            throw new AccountNotFoundException();
        }
        Account account = accounts.get(id);
        System.out.println("\n----- Mini Statement -----");
        System.out.println("Account ID: " + account.id + "  Name: " + account.name);
        if (account.statement.isEmpty()) {
            System.out.println("No transactions yet.");
        } else {
            int start = Math.max(0, account.statement.size() - 5); 
            for (int i = start; i < account.statement.size(); i++) {
                System.out.println(account.statement.get(i));
            }
        }
        System.out.println("Current Balance: " + account.balance);
        System.out.println("---------------------------");
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n1. Create Account");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Check Balance");
            System.out.println("5. Mini Statement");
            System.out.println("6. Transfer");
            System.out.println("7. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            try {
                if (choice == 1) {
                    sc.nextLine();
                    System.out.print("Enter name: ");
                    String name = sc.nextLine();
                    int id = createAccount(name);
                    System.out.println("Account created successfully");
                    System.out.println("Account ID: " + id);
                } else if (choice == 2) {
                    System.out.print("Enter ID: ");
                    int id = sc.nextInt();
                    System.out.print("Enter amount: ");
                    double amount = sc.nextDouble();
                    deposit(id, amount);
                    System.out.println("Money deposited successfully");
                } else if (choice == 3) {
                    System.out.print("Enter ID: ");
                    int id = sc.nextInt();
                    System.out.print("Enter amount: ");
                    double amount = sc.nextDouble();
                    withdraw(id, amount);
                    System.out.println("Money withdrawn successfully");
                } else if (choice == 4) {
                    System.out.print("Enter ID: ");
                    int id = sc.nextInt();
                    System.out.println("Balance: " + getBalance(id));
                } else if (choice == 5) {
                    System.out.print("Enter ID: ");
                    int id = sc.nextInt();
                    printMiniStatement(id);
                } else if (choice == 6) {
                    System.out.print("Enter Sender Account ID: ");
                    int fromId = sc.nextInt();
                    System.out.print("Enter Receiver Account ID: ");
                    int toId = sc.nextInt();
                    System.out.print("Enter amount: ");
                    double amount = sc.nextDouble();
                    transfer(fromId, toId, amount);
                    System.out.println("Amount transferred successfully");
                } else if (choice == 7) {
                    System.out.println("Thank you");
                    break;
                } else {
                    System.out.println("Invalid choice");
                }
            } catch (AccountNotFoundException e) {
                System.out.println("Account not found");
            } catch (InsufficientFundsException e) {
                System.out.println("Insufficient balance - Transaction Failed");
            }
        }
        sc.close();
    }
}