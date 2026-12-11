import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

// This class is responsible for reading transactions from a CSV file and converting them into Transaction objects.
public class BankReader {
    public record Transaction(String AccountName, long AccountNumber, LocalDate Date, LocalTime Time, String Currency, float Amount, String TransactionType, float Balance) {}

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("d/M/yyyy");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("H:mm:ss");

    public static List<Transaction> readTransactions(Path csvPath) throws IOException {
        List<Transaction> transactions = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(csvPath)) {
            String line = reader.readLine();
            if (line == null) {
                return transactions;
            }

            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }

                String[] cols = line.split(",", -1);
                if (cols.length < 8) {
                    throw new IllegalArgumentException("Expected 8 columns, got " + cols.length + ": " + line);
                }

                try {

                    String AccountName = RequireNonEmpty(cols[0].trim());
                    Long AccountNumber = Long.parseLong(RequireNonEmpty(cols[1].trim()));
                    LocalDate Date = LocalDate.parse(RequireNonEmpty(cols[2].trim()), DATE_FORMAT);
                    LocalTime Time = LocalTime.parse(RequireNonEmpty(cols[3].trim()), TIME_FORMAT);
                    String Currency = RequireNonEmpty(cols[4].trim());
                    Float Amount = Float.parseFloat(RequireNonEmpty(cols[5].trim()));
                    String TransactionType = RequireNonEmpty(cols[6].trim());
                    Float Balance = Float.parseFloat(RequireNonEmpty(cols[7].trim()));

                    transactions.add(new Transaction(AccountName, AccountNumber, Date, Time, Currency, Amount, TransactionType, Balance));
                } catch (IllegalArgumentException e) {
                    continue;
                }
            }
        }
        return transactions;
    }
    // Validates that the provided string is not null or empty. If it is, an IllegalArgumentException is thrown.
    private static String RequireNonEmpty(String value) {
        if (value == null || value.isEmpty()) {
            throw new IllegalArgumentException("Missing value");
        }
        return value;
    }
}