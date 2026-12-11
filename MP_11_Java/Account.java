import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.time.LocalDate;

public class Account {
    private String accountName;
    private long accountNumber;
    private float balance;
    private LocalDate OpeningDate;
    private ArrayList<Transaction> transactions;

    public Account(String newName, long newAccountNumber, float newBalance) {
        this.accountName = newName;
        this.accountNumber = newAccountNumber;
        this.balance = newBalance;
        this.OpeningDate = LocalDate.now();
        this.transactions = new ArrayList<>();
    }

    public void addTransaction(Transaction transaction) {
        if (transaction != null) {
            this.transactions.add(transaction);
        }
    }

    public List<Transaction> GetTransactions() {
        return Collections.unmodifiableList(this.transactions);
    }

    public String GetAccountName() {
        return this.accountName;
    }

    public long GetAccountNumber() {
        return this.accountNumber;
    }

    public float GetBalance() {
        return this.balance;
    }

    public LocalDate GetOpeningDate() {
        return this.OpeningDate;
    }

    public void SetOpeningDate(LocalDate newOpeningDate) {
        if (newOpeningDate != null) {
            this.OpeningDate = newOpeningDate;
        }
    }

    public void SetAccountName(String newName) {
        this.accountName = newName;
    }

    public void SetAccountNumber(long newAccountNumber) {
        this.accountNumber = newAccountNumber;
    }

    public void SetBalance(float newBalance) {
        this.balance = newBalance;
    }
}