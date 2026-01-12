package com.banksim.di;

import com.banksim.infra.InMemoryAccountRepository;
import com.banksim.infra.InMemoryClientRepository;
import com.banksim.infra.InMemoryTransactionRepository;
import com.banksim.infra.JavaRandomProvider;
import com.banksim.ports.*;

import com.banksim.services.BankServiceImpl;
import com.banksim.services.DepositServiceImpl;
import com.banksim.services.LoanServiceImpl;

import com.banksim.services.events.ConsoleRateLogger;
import com.banksim.services.events.ExchangeRatePublisher;
import com.banksim.services.factory.DepositFactoryImpl;
import com.banksim.services.factory.LoanFactoryImpl;
import com.banksim.services.interest.ConservativeDepositStrategy;
import com.banksim.services.loan.BasicLoanApprovalStrategy;

public class AppContainer {
    // Infrastructure
    private final RandomProvider randomProvider = new JavaRandomProvider();
    private final ClientRepository clientRepository = new InMemoryClientRepository();
    private final AccountRepository accountRepository = new InMemoryAccountRepository();
    private final TransactionRepository transactionRepository = new InMemoryTransactionRepository();

    // Patterns: Strategy + Factory
    private final DepositInterestStrategy depositInterestStrategy = new ConservativeDepositStrategy();
    private final DepositFactory depositFactory = new DepositFactoryImpl(depositInterestStrategy);

    private final LoanApprovalStrategy loanApprovalStrategy = new BasicLoanApprovalStrategy(randomProvider);
    private final LoanFactory loanFactory = new LoanFactoryImpl();

    // Observer
    private final ExchangeRatePublisher ratePublisher = new ExchangeRatePublisher();

    // Services
    private final DepositService depositService =
            new DepositServiceImpl(accountRepository, transactionRepository, depositFactory);

    private final LoanService loanService =
            new LoanServiceImpl(clientRepository, accountRepository, transactionRepository, loanApprovalStrategy, loanFactory);

    private final BankService bankService =
            new BankServiceImpl(
                    clientRepository,
                    accountRepository,
                    transactionRepository,
                    depositService,
                    loanService,
                    randomProvider,
                    ratePublisher
            );

    public AppContainer() {
        // подписчик на обновление курсов
        ratePublisher.subscribe(new ConsoleRateLogger());
    }

    public BankService bankService() {
        return bankService;
    }
}