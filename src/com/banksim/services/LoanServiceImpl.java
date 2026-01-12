package com.banksim.services;

import com.banksim.domain.Loan;
import com.banksim.domain.Transaction;
import com.banksim.ports.*;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

public class LoanServiceImpl implements LoanService {
    private final ClientRepository clients;
    private final AccountRepository accounts;
    private final TransactionRepository transactions;

    // Strategy + Factory
    private final LoanApprovalStrategy approvalStrategy;
    private final LoanFactory loanFactory;

    private final Map<String, Loan> loans = new HashMap<>();
    private final AtomicLong seq = new AtomicLong(3000);

    public LoanServiceImpl(
            ClientRepository clients,
            AccountRepository accounts,
            TransactionRepository transactions,
            LoanApprovalStrategy approvalStrategy,
            LoanFactory loanFactory
    ) {
        this.clients = clients;
        this.accounts = accounts;
        this.transactions = transactions;
        this.approvalStrategy = approvalStrategy;
        this.loanFactory = loanFactory;
    }

    private String id(String prefix) {
        return prefix + "-" + seq.incrementAndGet();
    }

    @Override
    public String requestLoan(String clientId, long amount, int months) {
        var client = clients.findById(clientId).orElseThrow(() -> new IllegalArgumentException("Client not found"));
        if (amount <= 0) throw new IllegalArgumentException("amount must be > 0");
        if (months <= 0) throw new IllegalArgumentException("months must be > 0");

        boolean approved = approvalStrategy.approve(client, amount, months);
        double rate = approvalStrategy.yearlyRate(client, amount, months);

        String loanId = id("L");
        Loan loan;

        if (approved) {
            // бизнес-правило: выдаём на первый доступный счёт клиента
            var accOpt = accounts.findByClientId(clientId).stream().findFirst();

            if (accOpt.isEmpty()) {
                // нет счёта -> отказ (ветвление)
                loan = loanFactory.createRejected(loanId, clientId, amount, months, rate, Instant.now());
            } else {
                var acc = accOpt.get();
                acc.add(amount);
                accounts.save(acc);

                transactions.save(new Transaction(id("T"), Transaction.Type.LOAN_DISBURSE, null, acc.id(), amount, Instant.now()));

                loan = loanFactory.createApproved(loanId, clientId, amount, months, rate, Instant.now());
            }
        } else {
            loan = loanFactory.createRejected(loanId, clientId, amount, months, rate, Instant.now());
        }

        loans.put(loanId, loan);
        return loanId + " (status=" + loan.status() + ", strategy=" + approvalStrategy.name() + ")";
    }

    @Override
    public void payMonthly(String loanId) {
        Loan loan = loans.get(loanId);
        if (loan == null) throw new IllegalArgumentException("Loan not found");
        if (loan.status() != Loan.Status.ACTIVE) throw new IllegalStateException("Loan is not active");

        double monthlyRate = loan.yearlyRate() / 12.0;
        long interest = Math.max(1, Math.round(loan.remaining() * monthlyRate));
        long principalPart = Math.max(1, loan.principal() / loan.months());
        long payment = Math.min(loan.remaining() + interest, principalPart + interest);

        var accs = accounts.findByClientId(loan.clientId());
        var payer = accs.stream().filter(a -> a.balance() >= payment).findFirst();
        if (payer.isEmpty()) throw new IllegalStateException("No account with enough funds for payment");

        var acc = payer.get();
        acc.subtract(payment);
        accounts.save(acc);

        loan.reduceRemaining(Math.min(principalPart, loan.remaining()));

        transactions.save(new Transaction(id("T"), Transaction.Type.LOAN_PAYMENT, acc.id(), null, payment, Instant.now()));
    }

    @Override
    public String loansInfoByClient(String clientId) {
        StringBuilder sb = new StringBuilder();
        boolean any = false;

        for (Loan l : loans.values()) {
            if (!l.clientId().equals(clientId)) continue;
            any = true;
            sb.append("  - ").append(l.id())
              .append(" status=").append(l.status())
              .append(" principal=").append(l.principal())
              .append(" remaining=").append(l.remaining())
              .append(" months=").append(l.months())
              .append(" rate=").append(l.yearlyRate())
              .append("\n");
        }

        if (!any) sb.append("  - none\n");
        return sb.toString();
    }
}