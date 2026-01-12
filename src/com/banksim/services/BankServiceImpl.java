package com.banksim.services;

import com.banksim.domain.Account;
import com.banksim.domain.Client;
import com.banksim.domain.Transaction;
import com.banksim.ports.*;

import com.banksim.services.events.ExchangeRatePublisher;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

public class BankServiceImpl implements BankService {
    private final ClientRepository clients;
    private final AccountRepository accounts;
    private final TransactionRepository transactions;
    private final DepositService depositService;
    private final LoanService loanService;
    private final RandomProvider random;

    // Observer publisher
    private final ExchangeRatePublisher ratePublisher;

    private final AtomicLong seq = new AtomicLong(1000);

    private final Map<String, Double> ratesToUAH = new HashMap<>();

    public BankServiceImpl(
            ClientRepository clients,
            AccountRepository accounts,
            TransactionRepository transactions,
            DepositService depositService,
            LoanService loanService,
            RandomProvider random,
            ExchangeRatePublisher ratePublisher
    ) {
        this.clients = clients;
        this.accounts = accounts;
        this.transactions = transactions;
        this.depositService = depositService;
        this.loanService = loanService;
        this.random = random;
        this.ratePublisher = ratePublisher;

        ratesToUAH.put("UAH", 1.0);
        ratesToUAH.put("USD", 39.0);
        ratesToUAH.put("EUR", 42.0);
    }

    private String id(String prefix) {
        return prefix + "-" + seq.incrementAndGet();
    }

    @Override
    public String createClient(String name, int riskScore) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name required");
        if (riskScore < 0 || riskScore > 100) throw new IllegalArgumentException("riskScore must be 0..100");

        String clientId = id("C");
        clients.save(new Client(clientId, name, riskScore));
        return clientId;
    }

    @Override
    public String openAccount(String clientId, String currency) {
        Client c = clients.findById(clientId).orElseThrow(() -> new IllegalArgumentException("Client not found"));
        validateCurrency(currency);

        String accId = id("A");
        accounts.save(new Account(accId, c.id(), currency));
        return accId;
    }

    @Override
    public void deposit(String accountId, long amount) {
        Account acc = getAccount(accountId);
        acc.add(amount);
        accounts.save(acc);

        transactions.save(new Transaction(id("T"), Transaction.Type.DEPOSIT, null, acc.id(), amount, Instant.now()));
    }

    @Override
    public void withdraw(String accountId, long amount) {
        Account acc = getAccount(accountId);
        acc.subtract(amount);
        accounts.save(acc);

        transactions.save(new Transaction(id("T"), Transaction.Type.WITHDRAW, acc.id(), null, amount, Instant.now()));
    }

    @Override
    public void transfer(String fromAccountId, String toAccountId, long amount) {
        if (fromAccountId.equals(toAccountId)) throw new IllegalArgumentException("Same accounts");

        Account from = getAccount(fromAccountId);
        Account to = getAccount(toAccountId);

        long credited = amount;
        if (!from.currency().equals(to.currency())) {
            credited = convert(amount, from.currency(), to.currency());
        }

        from.subtract(amount);
        to.add(credited);

        accounts.save(from);
        accounts.save(to);

        transactions.save(new Transaction(id("T"), Transaction.Type.TRANSFER, from.id(), to.id(), amount, Instant.now()));
    }

    @Override
    public String openDeposit(String accountId, long amount, int days) {
        return depositService.openDeposit(accountId, amount, days);
    }

    @Override
    public void accrueDeposits() {
        depositService.accrueAll();
    }

    @Override
    public String requestLoan(String clientId, long amount, int months) {
        return loanService.requestLoan(clientId, amount, months);
    }

    @Override
    public void payLoanMonthly(String loanId) {
        loanService.payMonthly(loanId);
    }

    @Override
    public void updateExchangeRates() {
        double usd = ratesToUAH.get("USD");
        double eur = ratesToUAH.get("EUR");

        usd = usd * random.nextDouble(0.95, 1.05);
        eur = eur * random.nextDouble(0.95, 1.05);

        ratesToUAH.put("USD", round2(usd));
        ratesToUAH.put("EUR", round2(eur));

        // Observer notify
        ratePublisher.notifyRates(Collections.unmodifiableMap(ratesToUAH));
    }

    @Override
    public String clientSummary(String clientId) {
        Client c = clients.findById(clientId).orElseThrow(() -> new IllegalArgumentException("Client not found"));

        StringBuilder sb = new StringBuilder();
        sb.append("Client: ").append(c.name()).append(" (").append(c.id()).append(")\n");
        sb.append("riskScore=").append(c.riskScore()).append("\n");

        sb.append("Accounts:\n");
        List<Account> accs = accounts.findByClientId(clientId);
        if (accs.isEmpty()) sb.append("  - none\n");
        for (Account a : accs) {
            sb.append("  - ").append(a.id()).append(" ").append(a.currency())
              .append(" balance=").append(a.balance()).append("\n");
        }

        sb.append("Exchange rates to UAH:\n");
        sb.append("  USD/UAH=").append(ratesToUAH.get("USD")).append("\n");
        sb.append("  EUR/UAH=").append(ratesToUAH.get("EUR")).append("\n");

        sb.append("\nLoans:\n");
        sb.append(loanService.loansInfoByClient(clientId));

        return sb.toString();
    }

    private Account getAccount(String id) {
        return accounts.findById(id).orElseThrow(() -> new IllegalArgumentException("Account not found"));
    }

    private void validateCurrency(String c) {
        if (!Set.of("UAH", "USD", "EUR").contains(c)) {
            throw new IllegalArgumentException("Unsupported currency: " + c);
        }
    }

    private long convert(long amount, String from, String to) {
        validateCurrency(from);
        validateCurrency(to);
        if (from.equals(to)) return amount;

        double fromToUah = ratesToUAH.get(from);
        double toToUah = ratesToUAH.get(to);

        double uah = amount * fromToUah;
        double result = uah / toToUah;

        return Math.max(1, Math.round(result));
    }

    private double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}