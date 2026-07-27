package com.brainstudio.paystream.account.service;

import com.brainstudio.paystream.account.dto.DebitRequest;
import com.brainstudio.paystream.account.exception.AccountNotFoundException;
import com.brainstudio.paystream.account.exception.InsufficientFundsException;
import com.brainstudio.paystream.account.model.Account;
import com.brainstudio.paystream.account.model.AccountLedger;
import com.brainstudio.paystream.account.model.TransactionType;
import com.brainstudio.paystream.account.repository.AccountLedgerRepository;
import com.brainstudio.paystream.account.repository.AccountRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final AccountLedgerRepository ledgerRepository;

    @Transactional
    public AccountLedger debit(DebitRequest debitRequest){
        if(ledgerRepository.findByTransactionIdAndTransactionType(debitRequest.transactionId(),
                TransactionType.DEBIT).isEmpty()){

            if(accountRepository.debit(debitRequest.accountId(), debitRequest.amount())==0){
                if(!accountExistsCheck(debitRequest.accountId())){
                    throw new AccountNotFoundException("Account : "+debitRequest.accountId()+" does not exist");
                }
                else {
                    throw new InsufficientFundsException("Account : "+debitRequest.accountId()+" has insufficient balance");
                }
            }
            Account account = accountRepository.getReferenceById(debitRequest.accountId());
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
    private boolean accountExistsCheck(Long accountId){
        return accountRepository.existsById(accountId);
    }
}
