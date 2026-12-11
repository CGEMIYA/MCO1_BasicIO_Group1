import java.time.LocalDate;
import java.time.LocalTime;

public class Transaction {
    private Account account;
    private LocalDate CurrentDate;
    private LocalTime CurrentTime;
    private String TransactionType;
    private float Amount;
    private float CurrentBalance;

    public Transaction(Account account, LocalDate currentDate, LocalTime currentTime, String transactionType, float amount, float currentBalance) {
        this.account = account;
        this.CurrentDate = currentDate;
        this.CurrentTime = currentTime;
        this.TransactionType = transactionType;
        this.Amount = amount;
        this.CurrentBalance = currentBalance;
    }

    public Account getAccount() {
        return this.account;
    }

    public LocalDate getCurrentDate() {
        return this.CurrentDate;
    }

    public LocalTime getCurrentTime() {
        return this.CurrentTime;
    }

    public String getTransactionType() {
        return this.TransactionType;
    }

    public float getAmount() {
        return this.Amount;
    }

    public float getCurrentBalance() {
        return this.CurrentBalance;
    }

    public void setAccount(Account account) {
        this.account = account;
    }

    public void setCurrentDate(LocalDate currentDate) {
        this.CurrentDate = currentDate;
    }

    public void setCurrentTime(LocalTime currentTime) {
        this.CurrentTime = currentTime;
    }

    public void setTransactionType(String transactionType) {
        this.TransactionType = transactionType;
    }

    public void setAmount(float amount) {
        this.Amount = amount;
    }

    public void setCurrentBalance(float currentBalance) {
        this.CurrentBalance = currentBalance;
    }   
}