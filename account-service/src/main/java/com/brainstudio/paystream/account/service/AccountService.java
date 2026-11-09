package com.brainstudio.paystream.account.service;

import com.brainstudio.paystream.account.dto.AccountRequestDto;
import com.brainstudio.paystream.account.dto.CreditRequest;
import com.brainstudio.paystream.account.dto.DebitRequest;
import com.brainstudio.paystream.account.exception.AccountCreationException;
import com.brainstudio.paystream.account.exception.AccountNotFoundException;
import com.brainstudio.paystream.account.exception.InsufficientFundsException;
import com.brainstudio.paystream.account.model.Account;
import com.brainstudio.paystream.account.model.AccountLedger;
import com.brainstudio.paystream.account.model.TransactionType;
import com.brainstudio.paystream.account.repository.AccountLedgerRepository;
import com.brainstudio.paystream.account.repository.AccountRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final AccountLedgerRepository ledgerRepository;

    @Transactional
    public AccountLedger debit(DebitRequest debitRequest){
        if(ledgerRepository.findByTransactionIdAndTransactionType(debitRequest.transactionId(),
                TransactionType.DEBIT).isEmpty()){

            if(accountRepository.debit(debitRequest.accountNumber(), debitRequest.amount())==0){
                if(!accountExistsCheck(debitRequest.accountNumber())){
                    throw new AccountNotFoundException("Account : "+debitRequest.accountNumber()+" does not exist");
                }
                else {
                    throw new InsufficientFundsException("Account : "+debitRequest.accountNumber()+" has insufficient balance");
                }
            }
            Account account = accountRepository.findByAccountNumber(debitRequest.accountNumber()).get();
            AccountLedger accountLedger = AccountLedger.builder()
                    .account(account)
                    .amount(debitRequest.amount())
                    .transactionId(debitRequest.transactionId())
                    .transactionType(TransactionType.DEBIT)
                    .timeStamp(Instant.now())
                    .build();
            return ledgerRepository.save(accountLedger);
        }

        return ledgerRepository.findByTransactionIdAndTransactionType(debitRequest.transactionId(), TransactionType.DEBIT).get();

    }
    private boolean accountExistsCheck(String accountNumber){
        return accountRepository.existsByAccountNumber(accountNumber);
    }

    @Transactional
    public AccountLedger credit(CreditRequest creditRequest){
        if(ledgerRepository.findByTransactionIdAndTransactionType(creditRequest.transactionId(),
                TransactionType.CREDIT).isPresent()){
            return ledgerRepository.findByTransactionIdAndTransactionType(creditRequest.transactionId(), TransactionType.CREDIT).get();
        }
        if(accountRepository.credit(creditRequest.accountNumber(),creditRequest.amount())==0){
            throw new AccountNotFoundException("Account : "+creditRequest.accountNumber()+" does not exist");
        }
        Account account = accountRepository.findByAccountNumber(creditRequest.accountNumber()).get();
        AccountLedger accountLedger= AccountLedger.builder()
                .account(account)
                .amount(creditRequest.amount())
                .transactionId(creditRequest.transactionId())
                .transactionType(TransactionType.CREDIT)
                .timeStamp(Instant.now())
                .build();

        return ledgerRepository.save(accountLedger);
    }

    @Transactional
    public Account createAccount(AccountRequestDto accountRequestDto){
        int max_attempt = 5;
        for(int attempt=1;attempt<=max_attempt;attempt++){
            try {
                Account account = Account.builder()
                        .accountNumber(generateAccountNumber())
                        .currency(accountRequestDto.currency())
                        .balance(BigDecimal.ZERO)
                        .build();
                return accountRepository.saveAndFlush(account);
            }
            catch (DataIntegrityViolationException ex){
            }
        }
        throw  new AccountCreationException("Unique Account Number could not be created");
    }

    private String generateAccountNumber() {
        long number = ThreadLocalRandom.current().nextLong(1_000_000_000L, 10_000_000_000L);
        return "ACC-" + number;
    }
}
