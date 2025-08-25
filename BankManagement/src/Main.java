import java.util.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
class Account{
private String accountNo;
private String accountHolderName;
private double balance;
private Stack<String> transactions;
private String password;
public Account(String accountNo,String accountHolderName,double initialBalance,String password){
    this.accountNo=accountNo;
    this.accountHolderName=accountHolderName;
    this.balance=initialBalance;
    this.password = password;
    this.transactions=new Stack<>();
    transactions.push("Account created with balance : "+initialBalance);
}
public void deposit(double amount){
    if (amount < 0) {
        System.out.println("Deposit amount must be positive.");
        return;
    }
    balance+=amount;
    transactions.push("Deposited : "+amount);
}
public void withdraw(double amount){
    if (amount < 0) {
        System.out.println("Withdrawal amount must be positive.");
        return;
    }
    if(amount<=balance){
        balance-=amount;
        transactions.push("Withdrawn : "+amount);
    }
    else{
        System.out.println("Insufficient funds");
    }
}
public void showTransactions(){
    if (transactions.isEmpty()) {
        System.out.println("No transactions found.");
    }else {
        for (String t : transactions) {
            System.out.println(t);
        }
    }
}
public double getBalance(){
    return balance;
    }
public String getAccountNumber(){
    return accountNo;
}
public String getAccountHolderName(){
    return accountHolderName;
}
public boolean verifyPassword(String inputPassword) {
    return this.password.equals(inputPassword);
}
}
class FundTransferRequest{
    String fromAccount;
    String toAccount;
    double amount;
    public FundTransferRequest(String from,String to,double amount){
        this.fromAccount=from;
        this.toAccount=to;
        this.amount=amount;
    }
}
class BankSystem{
    private String currentLoggedInAccount = null;
    private HashMap<String,Account> accounts;
    private Queue<FundTransferRequest> transferQueue=new LinkedList<>();
    public BankSystem(){
        accounts=new HashMap<>();
    }
    public boolean login(String accNo, String password) {
        if (isLoggedIn()) {
            System.out.println("Already logged in. Please logout first.");
            return false;
        }
        if (accNo == null || password == null || accNo.isEmpty() || password.isEmpty()) {
            System.out.println("Account number and password cannot be empty.");
            return false;
        }
        if (!accounts.containsKey(accNo)) {
            System.out.println("Account does not exist.");
            return false;
        }
        Account acc = accounts.get(accNo);
        if (acc.verifyPassword(password)) {
            currentLoggedInAccount = accNo;
            System.out.println("Login successful.");
            return true;
        } else {
            System.out.println("Incorrect password.");
            return false;
        }
    }

    public void logout() {
        currentLoggedInAccount = null;
        System.out.println("Logged out successfully.");
    }

    public boolean isLoggedIn() {
        return currentLoggedInAccount != null;
    }

    public String getCurrentAccount() {
        return currentLoggedInAccount;
    }
    public void createAccount(String accNo,String name,double deposit,String password){
        if (accNo == null || accNo.isEmpty() || name == null || name.isEmpty() || password == null || password.isEmpty()) {
            System.out.println("Account number, name, and password cannot be empty.");
            return;
        }
        if(accounts.containsKey(accNo)){
            System.out.println("Account number already exists");
        }
        else{
            accounts.put(accNo,new Account(accNo,name,deposit,password));
            System.out.println("Account created successfully");
        }
    }
    public void deposit(double deposit){
        if (!isLoggedIn()) return;
        Account acc = accounts.get(currentLoggedInAccount);
        acc.deposit(deposit);
        System.out.println("Transaction successful. Current balance: " +acc.getBalance());
    }
    public void withdraw(double amount){
        if (!isLoggedIn()) return;
        Account acc = accounts.get(currentLoggedInAccount);
        acc.withdraw(amount);
        System.out.println("Transaction successful. Current balance: " +acc.getBalance());
    }
    public void showBalance(){
        if (!isLoggedIn()) return;
        Account acc = accounts.get(currentLoggedInAccount);
        System.out.println("Current balance : " + acc.getBalance());
    }
    public void showTransactions(){
        if (!isLoggedIn()) return;
        Account acc = accounts.get(currentLoggedInAccount);
        acc.showTransactions();

    }
    public void addTransferRequest(String to,double amount){
        if (!isLoggedIn()) return;
        if (to == null || to.isEmpty()) {
            System.out.println("Receiver account cannot be empty.");
            return;
        }
        String from = currentLoggedInAccount;
        if (from.equals(to)) {
            System.out.println("Cannot transfer to the same account.");
            return;
        }
        if (!accounts.containsKey(to)) {
            System.out.println("Receiver account does not exist.");
            return;
        }
        transferQueue.add(new FundTransferRequest(from, to, amount));
    }
    public void processTransferRequests(){
        while (!transferQueue.isEmpty()){
            FundTransferRequest req=transferQueue.remove();
            Account sender=accounts.get(req.fromAccount);
            Account receiver=accounts.get(req.toAccount);
            if(sender.getBalance()>=req.amount){
                sender.withdraw(req.amount);
                receiver.deposit(req.amount);
                System.out.println("Successfully transfered "+req.amount+" from account number "+req.fromAccount+" to" +
                        " account number "+req.toAccount);
            }
            else{
                System.out.println("Transfer failed : Insufficient funds in account number: "+req.fromAccount);
            }
        }
    }
    public void searchByName(String name){
        if (name == null || name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }
        boolean found = false;
        for(Account acc : accounts.values()){
            if(acc.getAccountHolderName().equalsIgnoreCase(name)){
                System.out.println("Found: Account No - " + acc.getAccountNumber());
                found = true;
            }
        }
        if(!found){
            System.out.println("No account found with name: " + name);
        }
    }
    public void searchByAccountNumber(String accNo){
        if (accNo == null || accNo.isEmpty()) {
            System.out.println("Account number cannot be empty.");
            return;
        }
        List<Account> list = new ArrayList<>(accounts.values());

        list.sort(Comparator.comparing(Account::getAccountNumber));

        int left = 0, right = list.size() - 1;
        while (left <= right){
            int mid = left + (right-left) / 2;
            String midAcc = list.get(mid).getAccountNumber();

            if (midAcc.equals(accNo)){
                System.out.println("Found: Account Holder - " + list.get(mid).getAccountHolderName());
                return;
            }
            else if (midAcc.compareTo(accNo) < 0){
                left = mid + 1;
            } else{
                right = mid - 1;
            }
        }
        System.out.println("Account number not found: " + accNo);
    }
    public void showAllAccounts(){
        if(accounts.isEmpty()){
            System.out.println("No accounts available.");
        } else {
            System.out.println("All Accounts:");
            for(Account acc : accounts.values()){
                System.out.println("Account No: " + acc.getAccountNumber() + ",Account Holder: " + acc.getAccountHolderName() + ",Balance: " + acc.getBalance());
            }
        }
    }

    public void deleteAccount(String accNo){
        if (accNo == null || accNo.isEmpty()) {
            System.out.println("Account number cannot be empty.");
            return;
        }
        if(accounts.containsKey(accNo)){
            accounts.remove(accNo);
            System.out.println("Account with Account No: " + accNo + " has been deleted successfully.");
        } else {
            System.out.println("Account number not found.");
        }
    }

    // Merge Sort to sort accounts by balance
    public void sortAccountsByBalance() {
        List<Account> accList = new ArrayList<>(accounts.values());
        if(accList.size()==0){
            System.out.println("No account found");
            return;

        }
        accList = mergeSort(accList);

        // Print the sorted accounts
        System.out.println("\nSorted Accounts by Balance (Ascending Order) :");
        for (Account acc : accList) {
            System.out.println("Account No: " + acc.getAccountNumber() + ",Account Holder: " + acc.getAccountHolderName() + ",Balance: " + acc.getBalance());
        }
    }

    // Helper function for Merge Sort
    private List<Account> mergeSort(List<Account> list) {
        if (list.size() <= 1) {
            return list;
        }

        int mid = list.size() / 2;
        List<Account> left = mergeSort(list.subList(0, mid));
        List<Account> right = mergeSort(list.subList(mid, list.size()));

        return merge(left, right);
    }

    // Merging two sorted lists
    private List<Account> merge(List<Account> left, List<Account> right) {
        List<Account> merged = new ArrayList<>();
        int i = 0, j = 0;

        while (i < left.size() && j < right.size()) {
            if (left.get(i).getBalance() <= right.get(j).getBalance()) {
                merged.add(left.get(i));
                i++;
            } else {
                merged.add(right.get(j));
                j++;
            }
        }

        // Add remaining elements from left or right
        while (i < left.size()) {
            merged.add(left.get(i));
            i++;
        }
        while (j < right.size()) {
            merged.add(right.get(j));
            j++;
        }

        return merged;
    }

    public void showAccountsInTable() {
        if (accounts.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No accounts available.");
            return;
        }

        // Create column headers
        String[] columns = {"Account No", "Account Holder", "Balance"};

        // Create data model
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0);
        for (Account acc : accounts.values()) {
            Object[] row = {
                    acc.getAccountNumber(),
                    acc.getAccountHolderName(),
                    acc.getBalance()
            };
            tableModel.addRow(row);
        }

        // Create table and scroll pane
        JTable table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);

        // Create frame to show table
        JFrame frame = new JFrame("All Bank Accounts");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(500, 300);
        frame.add(scrollPane);
        frame.setVisible(true);
    }

}
public class Main {
    public static void main(String[] args) {
BankSystem bankSystem=new BankSystem();
        Scanner sc=new Scanner(System.in);
        while(true){
            System.out.println("0. Login\n1. Create Account\n2. Deposit\n3. Withdraw\n4. Check Balance\n5. Show Transactions\n6. Add transfer request\n7. Process all fund transfers\n8. Search Account by Holder Name\n9. Search Account by Account Number\n10. Show all accounts\n11. Show All Accounts (GUI)\n12. Delete Account\n13. Sort accounts by balance\n14. Logout\n15. Exit");
            int choice = -1;  // Default value to catch invalid inputs
            try {
                choice = sc.nextInt();
                sc.nextLine();  // Consume leftover newline character
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a valid number.");
                sc.nextLine();  // Consume invalid input to avoid infinite loop
                continue;
            }
            if(choice==0){
                System.out.print("Enter account number: ");
                String accNo = sc.nextLine();
                System.out.print("Enter password: ");
                String pass = sc.nextLine();
                bankSystem.login(accNo, pass);
            }
            else if(choice==1){
                System.out.println("Enter account number:");
                String accNo=sc.nextLine();
                System.out.println("Enter account holder name:");
                String accountHolderName=sc.nextLine();
                System.out.println("Enter initial balance:");
                double initialDeposit=0;
                try {
                    initialDeposit = sc.nextDouble();
                    sc.nextLine();
                } catch (InputMismatchException e) {
                    System.out.println("Invalid input. Please enter a numeric value.");
                    sc.nextLine(); // Clear the buffer
                    continue;
                }
                System.out.println("Enter password:");
                String password = sc.nextLine();
                bankSystem.createAccount(accNo,accountHolderName,initialDeposit,password);
            }
            else if(choice==2){
                if (bankSystem.isLoggedIn()) {
                    System.out.print("Enter deposit amount: ");
                    double amt=0;
                    try {
                        amt = sc.nextDouble();
                        sc.nextLine();
                    } catch (InputMismatchException e) {
                        System.out.println("Invalid input. Please enter a numeric value.");
                        sc.nextLine(); // Clear the buffer
                        continue;
                    }
                    bankSystem.deposit(amt);
                } else System.out.println("Please login first.");
            }
            else if(choice==3){
                if (bankSystem.isLoggedIn()) {
                    System.out.print("Enter withdraw amount: ");
                    double amt=0;
                    try {
                        amt = sc.nextDouble();
                        sc.nextLine();
                    } catch (InputMismatchException e) {
                        System.out.println("Invalid input. Please enter a numeric value.");
                        sc.nextLine(); // Clear the buffer
                        continue;
                    }
                    bankSystem.withdraw(amt);
                } else System.out.println("Please login first.");
            }
            else if(choice==4){
                if (bankSystem.isLoggedIn()) {
                    bankSystem.showBalance();
                } else System.out.println("Please login first.");
            }
            else if(choice==5) {
                if (bankSystem.isLoggedIn()) {
                bankSystem.showTransactions();
            } else System.out.println("Please login first.");
            }
            else if(choice==6){
                if (bankSystem.isLoggedIn()) {
                    System.out.print("Enter receiver account: ");
                    String to = sc.nextLine();
                    System.out.print("Enter amount: ");
                    double amt=0;
                    try {
                        amt = sc.nextDouble();
                        sc.nextLine();
                    } catch (InputMismatchException e) {
                        System.out.println("Invalid input. Please enter a numeric value.");
                        sc.nextLine(); // Clear the buffer
                        continue;
                    }
                    bankSystem.addTransferRequest(to, amt);
                } else System.out.println("Please login first.");
            }
            else if(choice==7){
                bankSystem.processTransferRequests();
            }
            else if(choice == 8){
                System.out.println("Enter account holder name:");
                String name = sc.nextLine();
                bankSystem.searchByName(name);
            }
            else if(choice == 9){
                System.out.println("Enter account number:");
                String accNo = sc.nextLine();
                bankSystem.searchByAccountNumber(accNo);
            }
            else if(choice == 10){
                bankSystem.showAllAccounts();
            }
            else if(choice==11){
                bankSystem.showAccountsInTable();
            }
            else if(choice == 12){
                System.out.println("Enter account number to delete:");
                String accNo = sc.nextLine();
                bankSystem.deleteAccount(accNo);
            }
            else if(choice==13){
                bankSystem.sortAccountsByBalance();
            }
            else if(choice==14){
                bankSystem.logout();
            }
            else if(choice==15){
                System.out.println("Exit successful");
                break;
            }
            else{
                System.out.println("Invalid choice");
            }
        }
    }

}