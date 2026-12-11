/********************
Last names: Bolanos, Gendernalik, Mallari, Roca
Language: Java
Paradigm(s): Object-Oriented Programming
********************/

import java.io.BufferedWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;
import java.util.HashMap;
import java.util.Map;

public class MP_11_Java {
    private static Scanner scanner = new Scanner(System.in);
    private static Map<String, Account> Accounts = new HashMap<>();
    private static Map<String, Float> Currencies = new HashMap<>();
    private static long highestNumber = 100000000;
    
    // Starts the program
    public static void main(String[] args) {
        InitializeCurrencies();
        MainMenu();
    }

    // Reads transactions from CSV on first run and prints them
    public static void LoadInitialTransactions(Path csvPath) {
        try {
            List<BankReader.Transaction> transactions = BankReader.readTransactions(csvPath);
            if (transactions.isEmpty()) {
                return;
            }

            for (BankReader.Transaction transaction : transactions) {
                if (!Accounts.containsKey(transaction.AccountName())) {
                    if (!transaction.TransactionType().equalsIgnoreCase("deposit")) {
                        continue;
                    }

                    if (transaction.Amount() < 5000) {
                        continue;
                    }

                    Account newAccount = new Account(transaction.AccountName(), (long)transaction.AccountNumber(), transaction.Balance());
                    // Imported accounts use their earliest recorded transaction date.
                    newAccount.SetOpeningDate(transaction.Date());
                    newAccount.addTransaction(new Transaction(newAccount, transaction.Date(), transaction.Time(), transaction.TransactionType(), transaction.Amount(), transaction.Balance()));
                    Accounts.put(newAccount.GetAccountName(), newAccount);
                    if (highestNumber <= transaction.AccountNumber()) {
                        highestNumber = transaction.AccountNumber() + 1;
                    }
                } else {
                    Account existingAccount = Accounts.get(transaction.AccountName());
                    // Keep the earliest recorded transaction date as the opening date.
                    if (transaction.Date().isBefore(existingAccount.GetOpeningDate())) {
                        existingAccount.SetOpeningDate(transaction.Date());
                    }
                    existingAccount.addTransaction(new Transaction(existingAccount, transaction.Date(), transaction.Time(), transaction.TransactionType(), transaction.Amount(), transaction.Balance()));
                    if (transaction.TransactionType().equalsIgnoreCase("deposit")) {
                        existingAccount.SetBalance(existingAccount.GetBalance() + transaction.Amount());
                    } else if (transaction.TransactionType().equalsIgnoreCase("withdrawal")) {
                        existingAccount.SetBalance(existingAccount.GetBalance() - transaction.Amount());
                    }
                    if (highestNumber <= transaction.AccountNumber()) {
                        highestNumber = transaction.AccountNumber() + 1;
                    }

                }
            }
            System.out.println();
        } catch (IOException e) {
            System.out.println("Could not read CSV file (" + csvPath + "): " + e.getMessage() + "\n");
        }
    }

    //Appends a new row to the CSV file
    public static void AppendRow(Path csvPath, String row) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(csvPath, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            writer.write(row);
            writer.newLine();
        }
    }

    //Sets up the initial currency conversion rates
    public static void InitializeCurrencies() {
        Currencies.put("PHP", 1.00f);
        Currencies.put("USD", 62.00f);
        Currencies.put("JPY", 0.40f);
        Currencies.put("GBP", 84.00f);
        Currencies.put("EUR", 72.00f);
        Currencies.put("CNY", 9.00f);
    }

    //Shows the main menu and handles user choices
    public static void MainMenu() {
        int choice = 0;
        while(choice != 7) {
            System.out.println("Select Transaction:"); 
            System.out.println("[1] Register Account Name"); 
            System.out.println("[2] Deposit Amount"); 
            System.out.println("[3] Withdraw Amount"); 
            System.out.println("[4] Currency Exchange"); 
            System.out.println("[5] Record Exchange Rates"); 
            System.out.println("[6] Show Interest Amount");
            System.out.println("[7] Generate Report");
            System.out.println("[8] Exit Program\n");

            try {
                System.out.print("Choice: ");
                choice = scanner.nextInt();
                scanner.nextLine();
            } catch (java.util.InputMismatchException e) {
                System.out.println("Invalid Choice. Please try again.\n");
                scanner.next();
                choice = 0;
                continue;
            }

            switch(choice) {
                case 1: RegisterAccount(); choice = BackToMainMenu(); break;
                case 2: DepositAmount(); choice = BackToMainMenu(); break;
                case 3: WithdrawAmount(); choice = BackToMainMenu(); break;
                case 4: CurrencyExchange(); choice = BackToMainMenu(); break;
                case 5: RecordExchange(); choice = BackToMainMenu(); break;
                case 6: ShowInterestAmount(); choice = BackToMainMenu(); break;
                case 7: GenerateReport(); choice = BackToMainMenu(); break;
                case 8: System.out.println("Exiting Program.\n"); break;
                default: System.out.println("Invalid Choice. Please try again.\n");
            }
        }
    }

    //Creates and saves a new account
    public static void RegisterAccount() {
        String AccountName;
        float DepositAmount = -9999;
        System.out.println("Register Account Name");
        System.out.print("Account Name: ");
        AccountName = scanner.nextLine();
    
        if (Accounts.containsKey(AccountName))
            System.out.println("\nAccount Already Exists.\n");
        
        else {
                while(DepositAmount == -9999) {
                        try {
                            System.out.print("\nInitial Deposit: ");
                            DepositAmount = scanner.nextFloat();
                            scanner.nextLine();
                        } catch (java.util.InputMismatchException e) {
                            System.out.println("Invalid Deposit Amount. Please try again.\n");
                            scanner.next();
                            continue;
                            }      
                    
                    if (DepositAmount < 5000)
                        System.out.println("Invalid Deposit Amount. \n");       

                    else {
                        Account NewAccount = new Account(AccountName, highestNumber ,DepositAmount);
                        Accounts.put(NewAccount.GetAccountName(), NewAccount);
                        highestNumber++;
                        NewAccount.addTransaction(new Transaction(NewAccount, java.time.LocalDate.now(), java.time.LocalTime.now(), "deposit", DepositAmount, DepositAmount));
                        try {
                            AppendRow(Path.of("bank_transactions.csv"), String.format("%s,%d,%s,%s,PHP,%.2f,deposit,%.2f", AccountName, NewAccount.GetAccountNumber(), java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")), java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("H:mm:ss")), DepositAmount, DepositAmount));
                        } catch (IOException e) {
                            System.out.println("Error occurred while appending row to CSV file.");
                        }
                        break;
                    }
                }
        }
    }

    //Adds money to an existing account
    public static void DepositAmount() {
        String AccountName;
        Account CurrentAccount;
        String CurrencyName;
        float ConversionRate;
        float DepositAmount = -9999;
        float ConvertedAmount;
        
        System.out.println("Deposit Amount");

        System.out.print("Account Name: ");
        AccountName = scanner.nextLine();

        if (!Accounts.containsKey(AccountName)) {
            System.out.println("\nAccount Does not Exists.\n");
            return;
        }

        else {
            CurrentAccount = Accounts.get(AccountName);
            System.out.printf("\nCurrent Balance: %.2f\n", CurrentAccount.GetBalance());
            System.out.print("Currency: ");
            CurrencyName = scanner.nextLine();

            if(!Currencies.containsKey(CurrencyName))
                System.out.println("\nUnknown Currency.\n");

            else
            {
                while(DepositAmount == -9999) {
                        try {
                            System.out.print("\nDeposit Amount (or type -1 to cancel): ");
                            DepositAmount = scanner.nextFloat();
                            scanner.nextLine();
                        } catch (java.util.InputMismatchException e) {
                            System.out.println("Invalid Deposit Amount. Please try again.\n");
                            scanner.next();
                            continue;
                            }      
                    
                    if (DepositAmount == -1) {
                        System.out.println("Cancelling Transaction.\n");
                        return;
                    }

                    if (DepositAmount < 0)
                        System.out.println("Invalid Deposit Amount. Cannot Deposit Negative Value.\n");       

                    else {
                        ConversionRate = Currencies.get(CurrencyName);
                        ConvertedAmount = DepositAmount * ConversionRate;

                        System.out.printf("Deposit Amount = %.2f\n", ConvertedAmount);
                        CurrentAccount.SetBalance(ConvertedAmount + CurrentAccount.GetBalance());
                        System.out.printf("Updated Balance = %.2f\n", CurrentAccount.GetBalance());
                        CurrentAccount.addTransaction(new Transaction(CurrentAccount, java.time.LocalDate.now(), java.time.LocalTime.now(), "deposit", ConvertedAmount, CurrentAccount.GetBalance()));
                        try {
                            AppendRow(Path.of("bank_transactions.csv"), String.format("%s,%d,%s,%s,%s,%.2f,deposit,%.2f", AccountName, CurrentAccount.GetAccountNumber(), java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")), java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("H:mm:ss")), "PHP", ConvertedAmount, CurrentAccount.GetBalance()));
                        } catch (IOException e) {
                            CurrentAccount.SetBalance(ConvertedAmount - CurrentAccount.GetBalance());
                            System.out.println("Error occurred while appending row to CSV file.");
                        }
                        break;
                    }
                }
            }
        }
    }

    //Removes money from an account if the balance is enough
    public static void WithdrawAmount() {
        String AccountName;
        Account CurrentAccount;
        String CurrencyName;
        float ConversionRate;
        float WithdrawAmount = -9999;
        float ConvertedAmount;
        
        System.out.println("Withdraw Amount");

        System.out.print("Account Name: ");
        AccountName = scanner.nextLine();

        if (!Accounts.containsKey(AccountName)) {
            System.out.println("\nAccount Does not Exists.\n");
            return;
        }

        else {
            CurrentAccount = Accounts.get(AccountName);
            System.out.printf("\nCurrent Balance: %.2f\n", CurrentAccount.GetBalance());
            System.out.print("Currency: ");
            CurrencyName = scanner.nextLine();

            if(!Currencies.containsKey(CurrencyName))
                System.out.println("\nUnknown Currency.\n");

            else
            {
                while(WithdrawAmount == -9999) {
                        try {
                            System.out.print("\nWithdraw Amount (or type -1 to cancel): ");
                            WithdrawAmount = scanner.nextFloat();
                            scanner.nextLine();
                        } catch (java.util.InputMismatchException e) {
                            System.out.println("Invalid Withdraw Amount. Please try again.\n");
                            scanner.next();
                            continue;
                            }      
                    
                    if (WithdrawAmount == -1) {
                        System.out.println("Cancelling Transaction.\n");
                        return;
                    }

                    if (WithdrawAmount < 0)
                        System.out.println("Invalid Withdraw Amount. Cannot Withdraw Negative Value.\n");       

                    ConversionRate = Currencies.get(CurrencyName);
                    ConvertedAmount = WithdrawAmount * ConversionRate;

                    if (ConvertedAmount > CurrentAccount.GetBalance())
                        System.out.println("Cannot withdraw more than current balance.\n");

                    else {
                        System.out.printf("Withdraw Amount = %.2f\n", ConvertedAmount);
                        CurrentAccount.SetBalance(CurrentAccount.GetBalance() - ConvertedAmount);
                        System.out.printf("Updated Balance = %.2f\n", CurrentAccount.GetBalance());
                        CurrentAccount.addTransaction(new Transaction(CurrentAccount, java.time.LocalDate.now(), java.time.LocalTime.now(), "withdrawal", ConvertedAmount, CurrentAccount.GetBalance()));
                        try {
                            AppendRow(Path.of("bank_transactions.csv"), String.format("%s,%d,%s,%s,%s,%.2f,withdrawal,%.2f", AccountName, CurrentAccount.GetAccountNumber(), java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")), java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("H:mm:ss")), "PHP", ConvertedAmount, CurrentAccount.GetBalance()));
                        } catch (IOException e) {
                            CurrentAccount.SetBalance(CurrentAccount.GetBalance() + ConvertedAmount);
                            System.out.println("Error occurred while appending row to CSV file.");
                        }
                        break;
                    }
                }
            }
        }
    }

    //Converts money from one currency to another
    public static void CurrencyExchange() {
        char ChoiceYesNo = 'y';
        int SourceChoice;
        float SourceAmount;
        int TargetChoice = 0;
        String SourceCurr;
        String TargetCurr;
        float SourceRate;
        float TargetRate;
        float ExchangeAmount;
        String YesNoInput;

        while (ChoiceYesNo == 'y' || ChoiceYesNo == 'Y') {
            System.out.println("Foreign Currency Exchange");
            System.out.println("Source Currency Option:");
            System.out.println("[1] Philippine Peso (PHP)");
            System.out.println("[2] United States Dollar (USD)");
            System.out.println("[3] Japanese Yen (JPY)");
            System.out.println("[4] British Pound Sterling (GBP)");
            System.out.println("[5] Euro (EUR)");
            System.out.println("[6] Chinese Yuan Renminni (CNY)\n");

            SourceChoice = 0;
            try {
                System.out.print("Source Currency: ");
                SourceChoice = scanner.nextInt();
                scanner.nextLine();
            } catch (java.util.InputMismatchException e) {
                System.out.println("Invalid choice. Please try again.\n");
                scanner.next();
                continue;
            }

            if (SourceChoice < 1 || SourceChoice > 6) {
                System.out.println("Invalid Source Currency option. Please try again.\n");
                continue;
            }

            SourceAmount = 0;
            try {
                System.out.print("Source Amount: ");
                SourceAmount = scanner.nextFloat();
                scanner.nextLine();
            } catch (java.util.InputMismatchException e) {
                System.out.println("Invalid Amount. Please try again.\n");
                scanner.next();
                continue;
            }

            System.out.println("\nExchanged Currency Options:");
            System.out.println("[1] Philippine Peso (PHP)");
            System.out.println("[2] United States Dollar (USD)");
            System.out.println("[3] Japanese Yen (JPY)");
            System.out.println("[4] British Pound Sterling (GBP)");
            System.out.println("[5] Euro (EUR)");
            System.out.println("[6] Chinese Yuan Renminni (CNY)\n");

            TargetChoice = 0;
            try {
                System.out.print("Exchange Currency: ");
                TargetChoice = scanner.nextInt();
                scanner.nextLine();
            } catch (java.util.InputMismatchException e) {
                System.out.println("Invalid choice. Please try again.\n");
                scanner.next();
                continue;
            }

            if (TargetChoice < 1 || TargetChoice > 6) {
                System.out.println("Invalid Exchange Currency option. Please try again.\n");
                continue;
            }

            SourceCurr = "";
            switch (SourceChoice) {
                case 1: SourceCurr = "PHP"; break;
                case 2: SourceCurr = "USD"; break;
                case 3: SourceCurr = "JPY"; break;
                case 4: SourceCurr = "GBP"; break;
                case 5: SourceCurr = "EUR"; break;
                case 6: SourceCurr = "CNY"; break;
            }

            TargetCurr = "";
            switch (TargetChoice) {
                case 1: TargetCurr = "PHP"; break;
                case 2: TargetCurr = "USD"; break;
                case 3: TargetCurr = "JPY"; break;
                case 4: TargetCurr = "GBP"; break;
                case 5: TargetCurr = "EUR"; break;
                case 6: TargetCurr = "CNY"; break;
            }

            SourceRate = Currencies.get(SourceCurr);
            TargetRate = Currencies.get(TargetCurr);

            ExchangeAmount = (SourceAmount * SourceRate) / TargetRate;

            System.out.printf("Exchange Amount: %.2f\n", ExchangeAmount);
            while (true) {
                        System.out.print("Convert another currency (Y/N)? ");
                        YesNoInput = scanner.nextLine().trim();

                        if (YesNoInput.equalsIgnoreCase("y")) {
                            ChoiceYesNo = 'y';
                            break;
                        } 
                        else if (YesNoInput.equalsIgnoreCase("n")) {
                            ChoiceYesNo = 'n';
                            break;
                        } 
                        else {
                            System.out.println("Invalid choice. Please enter Y or N.\n");
                        }
                    }
        }
    }

    //Updates the exchange rate for a currency
    public static void RecordExchange() {
        int choice = 0;
        String input;
        String CurrencyName;
        float rate;

        while (choice != 7) {
            System.out.println("Record Exchange Rate\n"); 
            System.out.println("[1] Philippine Peso (PHP)"); 
            System.out.println("[2] United States Dollar (USD)"); 
            System.out.println("[3] Japanese Yen (JPY)"); 
            System.out.println("[4] British Pound Sterling (GBP)"); 
            System.out.println("[5] Euro (EUR)"); 
            System.out.println("[6] Chinese Yuan Renminbi (CNY)");

            System.out.print("Select Foreign Currency: ");
            input = scanner.nextLine().trim();
            input = input.replace("[", "").replace("]", "").trim();

            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid Choice. Please try again.\n");
                choice = 0;
                continue;
            }

            if (choice >= 1 && choice <= 6) {
                CurrencyName = "";
                switch (choice) {
                    case 1: CurrencyName = "PHP"; break;
                    case 2: CurrencyName = "USD"; break;
                    case 3: CurrencyName = "JPY"; break;
                    case 4: CurrencyName = "GBP"; break;
                    case 5: CurrencyName = "EUR"; break;
                    case 6: CurrencyName = "CNY"; break;
                }

                rate = -1;
                while (true) {
                    try {
                        System.out.print("Exchange Rate: ");
                        rate = scanner.nextFloat();
                        scanner.nextLine();
                        
                        if (rate < 0) {
                            System.out.println("Exchange rate cannot be negative. Please try again.\n");
                            continue;
                        }
                        break;
                    } catch (java.util.InputMismatchException e) {
                        System.out.println("Invalid Exchange Rate. Please try again.\n");
                        scanner.next();
                    }
                }
                Currencies.put(CurrencyName, rate);
                break;
            } 
            else {
                System.out.println("Invalid Choice. Please try again.\n");
            }
        }
    }

    //Calculates and displays daily interest for an account over time
    public static void ShowInterestAmount() {
        String AccountName;
        Account CurrentAccount;
        String CurrencyName;
        int TotalDays = 0;
        float ConversionRate;
        float CurrentBalanceInCurrency;
        float AnnualInterestRate;
        float Balance;
        float DailyInterest;

        System.out.println("Show Interest Amount");
        System.out.print("Account Name: ");
        AccountName = scanner.nextLine();

        if (!Accounts.containsKey(AccountName)) {
            System.out.println("\nAccount Does not Exist.\n");
            return;
        }

        CurrentAccount = Accounts.get(AccountName);
        System.out.print("Currency: ");
        CurrencyName = scanner.nextLine();

        if (!Currencies.containsKey(CurrencyName)) {
            System.out.println("\nUnknown Currency.\n");
            return;
        }

        ConversionRate = Currencies.get(CurrencyName);
        CurrentBalanceInCurrency = CurrentAccount.GetBalance() / ConversionRate;
        System.out.printf("Current Balance: %.2f\n", CurrentBalanceInCurrency);
        System.out.println("Currency: " + CurrencyName);
        System.out.println("Interest Rate: 5%");

        try {
            System.out.print("Total Number of Days: ");
            TotalDays = scanner.nextInt();
            scanner.nextLine();
        } catch (java.util.InputMismatchException e) {
            System.out.println("Invalid number of days. Please try again.\n");
            scanner.next();
            return;
        }

        if (TotalDays <= 0) {
            System.out.println("Number of days must be greater than zero.\n");
            return;
        }

        System.out.println("\nTotal Number of Days: " + TotalDays + " days\n");
        System.out.println("Day | Interest | Balance |");
        AnnualInterestRate = 0.05f;
        Balance = CurrentBalanceInCurrency;

        for (int day = 1; day <= TotalDays; day++) {
            DailyInterest = Balance * (AnnualInterestRate / 365.0f);
            Balance += DailyInterest;
            
            System.out.printf("%-3d | %-8.2f | %.2f |\n", day, DailyInterest, Balance);
        }
    }

    //Generates reports based on account data
    public static void ReportOne() {
        final float MinimumAverageDailyBalance = 100000.00f;
        final float GoldThreshold = 500000.00f;
        final float PlatinumThreshold = 1000000.00f;
        Path OutputPath = Path.of("report1_banking_privilege_tiers.csv");

        class TierRow {
            final String AccountName;
            final long AccountAge;
            final float CurrentBalance;
            final float AverageDailyBalance;
            final String PrivilegeTier;

            TierRow(String AccountName, long AccountAge, float CurrentBalance, float AverageDailyBalance, String PrivilegeTier) {
                this.AccountName = AccountName;
                this.AccountAge = AccountAge;
                this.CurrentBalance = CurrentBalance;
                this.AverageDailyBalance = AverageDailyBalance;
                this.PrivilegeTier = PrivilegeTier;
            }
        }

        java.util.List<TierRow> rows = new java.util.ArrayList<>();
        java.time.LocalDate Today = java.time.LocalDate.now();
        java.time.YearMonth LastMonth = java.time.YearMonth.from(Today).minusMonths(1);
        java.time.LocalDate MonthStart = LastMonth.atDay(1);
        java.time.LocalDate MonthEnd = LastMonth.atEndOfMonth();
        int DaysInMonth = LastMonth.lengthOfMonth();

        for (Account CurrentAccount : Accounts.values()) {
            long AccountAge = java.time.temporal.ChronoUnit.DAYS.between(CurrentAccount.GetOpeningDate(), Today);
            if (AccountAge < 0) {
                AccountAge = 0;
            }

            float CurrentBalance = CurrentAccount.GetBalance();
            java.util.List<Transaction> TxList = CurrentAccount.GetTransactions();
            if (TxList != null && !TxList.isEmpty()) {
                CurrentBalance = TxList.get(TxList.size() - 1).getCurrentBalance();
            }

            java.util.TreeMap<java.time.LocalDate, Float> EndOfDayBalances = new java.util.TreeMap<>();
            if (TxList != null) {
                for (Transaction transaction : TxList) {
                    java.time.LocalDate TransactionDate = transaction.getCurrentDate();
                    if (!TransactionDate.isAfter(MonthEnd)) {
                        EndOfDayBalances.put(TransactionDate, transaction.getCurrentBalance());
                    }
                }
            }

            float RunningBalance = CurrentAccount.GetOpeningDate().isAfter(MonthStart) ? 0.0f : CurrentBalance;

            java.util.Map.Entry<java.time.LocalDate, Float> PriorEntry = EndOfDayBalances.lowerEntry(MonthStart);
            if (PriorEntry != null) {
                RunningBalance = PriorEntry.getValue();
            }

            float SumEndOfDayBalances = 0.0f;
            for (int Day = 1; Day <= DaysInMonth; Day++) {
                java.time.LocalDate CurrentDay = LastMonth.atDay(Day);
                if (EndOfDayBalances.containsKey(CurrentDay)) {
                    RunningBalance = EndOfDayBalances.get(CurrentDay);
                }
                if (!CurrentDay.isBefore(CurrentAccount.GetOpeningDate())) {
                    SumEndOfDayBalances += RunningBalance;
                }
            }

            float AverageDailyBalance = SumEndOfDayBalances / DaysInMonth;

            if (AverageDailyBalance >= MinimumAverageDailyBalance) {
                String PrivilegeTier;
                if (AverageDailyBalance >= PlatinumThreshold) {
                    PrivilegeTier = "Platinum";
                } else if (AverageDailyBalance >= GoldThreshold) {
                    PrivilegeTier = "Gold";
                } else {
                    PrivilegeTier = "Silver";
                }

                rows.add(new TierRow(CurrentAccount.GetAccountName(), AccountAge, CurrentBalance, AverageDailyBalance, PrivilegeTier));
            }
        }

        rows.sort((First, Second) -> Float.compare(Second.AverageDailyBalance, First.AverageDailyBalance));

        try (BufferedWriter writer = Files.newBufferedWriter(OutputPath, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            writer.write("AccountName,AccountAge,CurrentBalance,AverageDailyBalance,PrivilegeTier");
            writer.newLine();
            for (TierRow row : rows) {
                writer.write(String.format(java.util.Locale.US, "%s,%d,%.2f,%.2f,%s", row.AccountName, row.AccountAge, row.CurrentBalance, row.AverageDailyBalance, row.PrivilegeTier));
                writer.newLine();
            }
            System.out.println("Report 1 generated: " + OutputPath);
        } catch (IOException Ex) {
            System.err.println("Error writing Report 1: " + Ex.getMessage());
        }
    }

    //Calculates and displays projected interest for all accounts over a specified period
    public static void ReportTwo() {
        float MinimumBalance = 10000.00f;
        float AnnualInterestRate = 0.05f;
        int Days = 30;
        Path outputPath = Path.of("report2_interest_expense_projection.csv");

        class ProjectionRow {
            final String AccountName;
            final float CurrentBalance;
            final float ExpectedInterest;

            ProjectionRow(String AccountName, float CurrentBalance, float ExpectedInterest) {
                this.AccountName = AccountName;
                this.CurrentBalance = CurrentBalance;
                this.ExpectedInterest = ExpectedInterest;
            }
        }

        java.util.List<ProjectionRow> rows = new java.util.ArrayList<>();
        for (Account account : Accounts.values()) {
            float LatestBalance = account.GetBalance();
            java.util.List<Transaction> TransactionList = account.GetTransactions();
            if (TransactionList != null && !TransactionList.isEmpty()) {
                LatestBalance = TransactionList.get(TransactionList.size() - 1).getCurrentBalance();
            }

            if (LatestBalance >= MinimumBalance) {
                float RunningBalance = LatestBalance;
                for (int day = 1; day <= Days; day++) {
                    float dailyInterest = RunningBalance * (AnnualInterestRate / 365.0f);
                    RunningBalance += dailyInterest;
                }
                float ExpectedInterest = RunningBalance - LatestBalance;
                rows.add(new ProjectionRow(account.GetAccountName(), LatestBalance, ExpectedInterest));
            }
        }

        rows.sort((a, b) -> Float.compare(b.ExpectedInterest, a.ExpectedInterest));

        try (BufferedWriter writer = Files.newBufferedWriter(outputPath, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            writer.write("AccountName,CurrentBalance,ExpectedInterest");
            writer.newLine();
            for (ProjectionRow row : rows) {
                writer.write(String.format(java.util.Locale.US, "%s,%.2f,%.2f", row.AccountName, row.CurrentBalance, row.ExpectedInterest));
                writer.newLine();
            }
            System.out.println("Report 2 generated: " + outputPath);
        } catch (IOException e) {
            System.err.println("Error writing to file: " + e.getMessage());
        }
    }
    
    //Generates a report of suspicious client behavior based on withdrawal amounts and turnover velocity
    public static void ReportThree() {
        final float SuspiciousWithdrawalThreshold = 500000.00f;
        final float SuspiciousTurnoverThreshold = 90.0f;
        Path OutputPath = Path.of("report3_suspicious_client_behavior.csv");

        class BehaviorRow {
            final String AccountName;
            final java.time.LocalDate Date;
            final float TotalWithdrawalAmounts;
            final int NumberOfDeposits;
            final float TotalDepositAmounts;
            final float TurnoverVelocity;
            final String RiskFlagLevel;

            BehaviorRow( String AccountName, java.time.LocalDate Date, float TotalWithdrawalAmounts, int NumberOfDeposits, float TotalDepositAmounts, float TurnoverVelocity, String RiskFlagLevel) {
                this.AccountName = AccountName;
                this.Date = Date;
                this.TotalWithdrawalAmounts = TotalWithdrawalAmounts;
                this.NumberOfDeposits = NumberOfDeposits;
                this.TotalDepositAmounts = TotalDepositAmounts;
                this.TurnoverVelocity = TurnoverVelocity;
                this.RiskFlagLevel = RiskFlagLevel;
            }
        }

        java.util.List<BehaviorRow> rows = new java.util.ArrayList<>();
        java.time.format.DateTimeFormatter DateFormatter = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");

        for (Account CurrentAccount : Accounts.values()) {
            java.util.Map<java.time.LocalDate, float[]> DailyTotals = new java.util.TreeMap<>();
            java.util.Map<java.time.LocalDate, Integer> DailyDepositCounts = new java.util.TreeMap<>();

            for (Transaction transaction : CurrentAccount.GetTransactions()) {
                java.time.LocalDate TransactionDate = transaction.getCurrentDate();
                DailyTotals.putIfAbsent(TransactionDate, new float[2]);
                DailyDepositCounts.putIfAbsent(TransactionDate, 0);

                if (transaction.getTransactionType().equalsIgnoreCase("withdrawal")) {
                    DailyTotals.get(TransactionDate)[0] += transaction.getAmount();
                } else if (transaction.getTransactionType().equalsIgnoreCase("deposit")) {
                    DailyTotals.get(TransactionDate)[1] += transaction.getAmount();
                    DailyDepositCounts.put(TransactionDate, DailyDepositCounts.get(TransactionDate) + 1);
                }
            }

            for (java.util.Map.Entry<java.time.LocalDate, float[]> Entry : DailyTotals.entrySet()) {
                java.time.LocalDate CurrentDate = Entry.getKey();
                float TotalWithdrawalAmounts = Entry.getValue()[0];
                float TotalDepositAmounts = Entry.getValue()[1];
                int NumberOfDeposits = DailyDepositCounts.getOrDefault(CurrentDate, 0);

                float TurnoverVelocity = TotalDepositAmounts > 0.0f ? (TotalWithdrawalAmounts / TotalDepositAmounts) * 100.0f : 0.0f;

                String RiskFlagLevel = (TotalWithdrawalAmounts >= SuspiciousWithdrawalThreshold || TurnoverVelocity >= SuspiciousTurnoverThreshold) ? "Suspicious" : "Normal";

                rows.add(new BehaviorRow(CurrentAccount.GetAccountName(), CurrentDate, TotalWithdrawalAmounts, NumberOfDeposits, TotalDepositAmounts, TurnoverVelocity, RiskFlagLevel));
            }
        }

        rows.sort((First, Second) -> {
            int DateCompare = First.Date.compareTo(Second.Date);
            if (DateCompare != 0) {
                return DateCompare;
            }
            return Second.RiskFlagLevel.compareTo(First.RiskFlagLevel);
        });

        try (BufferedWriter writer = Files.newBufferedWriter(OutputPath, StandardCharsets.UTF_8, StandardOpenOption.CREATE,StandardOpenOption.TRUNCATE_EXISTING)) {
            writer.write("AccountName,Date,TotalWithdrawalAmounts,NumberOfDeposits,TotalDepositAmounts,TurnoverVelocity,RiskFlagLevel");
            writer.newLine();
            for (BehaviorRow row : rows) {
                writer.write(String.format(java.util.Locale.US, "%s,%s,%.2f,%d,%.2f,%.2f,%s",row.AccountName, row.Date.format(DateFormatter), row.TotalWithdrawalAmounts, row.NumberOfDeposits, row.TotalDepositAmounts, row.TurnoverVelocity, row.RiskFlagLevel));
                writer.newLine();
            }
            System.out.println("Report 3 generated: " + OutputPath);
        } catch (IOException Ex) {
            System.err.println("Error writing Report 3: " + Ex.getMessage());
        }
    }

    //Generates a per-account summary of transaction activity and cash flow
    public static void ReportFour() {
        Path OutputPath = Path.of("report4_customer_transaction_activity.csv");

        class ActivityRow {
            final String AccountName;
            final int TransactionCount;
            final int DepositCount;
            final float TotalDeposits;
            final int WithdrawalCount;
            final float TotalWithdrawals;
            final float NetCashFlow;
            final float LargestDeposit;
            final float LargestWithdrawal;
            final float LatestBalance;
            final float TotalActivity;

            ActivityRow(String AccountName, int TransactionCount, int DepositCount,
                        float TotalDeposits, int WithdrawalCount, float TotalWithdrawals,
                        float NetCashFlow, float LargestDeposit, float LargestWithdrawal,
                        float LatestBalance) {
                this.AccountName = AccountName;
                this.TransactionCount = TransactionCount;
                this.DepositCount = DepositCount;
                this.TotalDeposits = TotalDeposits;
                this.WithdrawalCount = WithdrawalCount;
                this.TotalWithdrawals = TotalWithdrawals;
                this.NetCashFlow = NetCashFlow;
                this.LargestDeposit = LargestDeposit;
                this.LargestWithdrawal = LargestWithdrawal;
                this.LatestBalance = LatestBalance;
                this.TotalActivity = TotalDeposits + TotalWithdrawals;
            }
        }

        java.util.List<ActivityRow> rows = new java.util.ArrayList<>();

        for (Account CurrentAccount : Accounts.values()) {
            int TransactionCount = 0;
            int DepositCount = 0;
            int WithdrawalCount = 0;
            float TotalDeposits = 0.0f;
            float TotalWithdrawals = 0.0f;
            float LargestDeposit = 0.0f;
            float LargestWithdrawal = 0.0f;
            float LatestBalance = CurrentAccount.GetBalance();
            java.time.LocalDateTime LatestTransactionDateTime = null;

            for (Transaction transaction : CurrentAccount.GetTransactions()) {
                if (transaction == null || transaction.getAmount() < 0.0f) {
                    continue;
                }

                String TransactionType = transaction.getTransactionType();
                if (TransactionType == null) {
                    continue;
                }

                if (TransactionType.equalsIgnoreCase("deposit")) {
                    TransactionCount++;
                    DepositCount++;
                    TotalDeposits += transaction.getAmount();
                    LargestDeposit = Math.max(LargestDeposit, transaction.getAmount());
                } else if (TransactionType.equalsIgnoreCase("withdrawal")) {
                    TransactionCount++;
                    WithdrawalCount++;
                    TotalWithdrawals += transaction.getAmount();
                    LargestWithdrawal = Math.max(LargestWithdrawal, transaction.getAmount());
                } else {
                    continue;
                }

                java.time.LocalDateTime TransactionDateTime = java.time.LocalDateTime.of(
                    transaction.getCurrentDate(), transaction.getCurrentTime()
                );
                if (LatestTransactionDateTime == null || TransactionDateTime.isAfter(LatestTransactionDateTime)) {
                    LatestTransactionDateTime = TransactionDateTime;
                    LatestBalance = transaction.getCurrentBalance();
                }
            }

            float NetCashFlow = TotalDeposits - TotalWithdrawals;
            rows.add(new ActivityRow(
                CurrentAccount.GetAccountName(), TransactionCount, DepositCount,
                TotalDeposits, WithdrawalCount, TotalWithdrawals, NetCashFlow,
                LargestDeposit, LargestWithdrawal, LatestBalance
            ));
        }

        // Most active accounts appear first, based on total money moved.
        rows.sort((First, Second) -> {
            int ActivityCompare = Float.compare(Second.TotalActivity, First.TotalActivity);
            if (ActivityCompare != 0) {
                return ActivityCompare;
            }
            return First.AccountName.compareToIgnoreCase(Second.AccountName);
        });

        // Quote comma-grouped numeric values so commas remain valid inside CSV fields.
        try (BufferedWriter writer = Files.newBufferedWriter(
                OutputPath, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            writer.write("AccountName,TransactionCount,DepositCount,TotalDeposits,WithdrawalCount,TotalWithdrawals,NetCashFlow,LargestDeposit,LargestWithdrawal,LatestBalance");
            writer.newLine();

            for (ActivityRow row : rows) {
                String SafeAccountName = "\"" + row.AccountName.replace("\"", "\"\"") + "\"";
                writer.write(String.format(java.util.Locale.US,
                    "%s,\"%,d\",\"%,d\",\"%,.2f\",\"%,d\",\"%,.2f\",\"%,.2f\",\"%,.2f\",\"%,.2f\",\"%,.2f\"",
                    SafeAccountName, row.TransactionCount, row.DepositCount,
                    row.TotalDeposits, row.WithdrawalCount, row.TotalWithdrawals,
                    row.NetCashFlow, row.LargestDeposit, row.LargestWithdrawal,
                    row.LatestBalance));
                writer.newLine();
            }
            System.out.println("Report 4 generated: " + OutputPath);
        } catch (IOException Ex) {
            System.err.println("Error writing Report 4: " + Ex.getMessage());
        }
    }

    //Generates a report of all transactions for all accounts
    public static void GenerateReport() {
        int choice = -1;
        while(choice != 0) {
            System.out.println("Generate Report\n"); 
            System.out.println("[1] Load the file"); 
            System.out.println("[2] Generate Report"); 
            try {
                System.out.print("Enter choice: ");
                choice = scanner.nextInt();
                scanner.nextLine();
            } catch (java.util.InputMismatchException e) {
                System.out.println("Invalid Choice. Please try again.\n");
                scanner.next();
                choice = -1;
                continue;
            }

            switch(choice) {
                case 1: LoadInitialTransactions(Path.of("bank_transactions.csv")); choice = 0; break;
                case 2: ReportOne(); ReportTwo(); ReportThree(); ReportFour(); choice = 0; break;
                default: System.out.println("Invalid Choice. Please try again.\n");
            }
        }
    }


    //Asks the user if they want to return to the main menu
    public static int BackToMainMenu() {
        String YesNoInput;     
        while (true) {
            System.out.print("\nBack to the Main Menu? (Y/N)? ");
            YesNoInput = scanner.nextLine().trim();

            if (YesNoInput.equalsIgnoreCase("y"))
                return 0;
            else if (YesNoInput.equalsIgnoreCase("n"))
                return 7;
            else
                System.out.println("Invalid choice. Please enter Y or N.\n");
        }
    }
}