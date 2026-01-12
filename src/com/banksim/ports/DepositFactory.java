package com.banksim.ports;

import com.banksim.domain.Deposit;
import java.time.Instant;

public interface DepositFactory {
    Deposit create(String depositId, String accountId, long amount, int days, Instant now);
}