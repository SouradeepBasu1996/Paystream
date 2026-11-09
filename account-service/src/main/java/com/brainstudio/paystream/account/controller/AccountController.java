package com.brainstudio.paystream.account.controller;

import com.brainstudio.paystream.account.dto.*;
import com.brainstudio.paystream.account.model.Account;
import com.brainstudio.paystream.account.model.AccountHolder;
import com.brainstudio.paystream.account.model.AccountLedger;
import com.brainstudio.paystream.account.service.AccountHolderService;
import com.brainstudio.paystream.account.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;
    private final AccountHolderService accountHolderService;

    @PostMapping("/{accountNumber}/debits")
    public ResponseEntity<DebitResponse> debit(@PathVariable("accountNumber") String accountNumber,
                                               @RequestHeader("Idempotency-Key") String transactionId,
                                               @RequestBody TransactionBody transactionBody){

        DebitRequest debitRequest =new DebitRequest(accountNumber,transactionId, transactionBody.amount());

        AccountLedger accountLedgerResponse = accountService.debit(debitRequest);

        DebitResponse debitResponse =new DebitResponse(accountLedgerResponse.getId(),
        accountNumber,
        accountLedgerResponse.getAmount(),
        accountLedgerResponse.getTransactionType(), accountLedgerResponse.getTimeStamp());

        return new ResponseEntity<>(debitResponse, HttpStatus.CREATED);
    }

    @PostMapping("/{accountNumber}/credits")
    public ResponseEntity<CreditResponse> credit(@PathVariable("accountNumber") String accountNumber,
                                                 @RequestHeader("Idempotency-Key") String transactionId,
                                                 @RequestBody TransactionBody transactionBody){
        CreditRequest creditRequest= new CreditRequest(accountNumber,transactionId, transactionBody.amount());

        AccountLedger accountLedgerResponse = accountService.credit(creditRequest);

        CreditResponse creditResponse = new CreditResponse(
                accountLedgerResponse.getId(),
                accountNumber,
                accountLedgerResponse.getAmount(),
                accountLedgerResponse.getTransactionType(),
                accountLedgerResponse.getTimeStamp());

        return new ResponseEntity<>(creditResponse,HttpStatus.CREATED);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<AccountResponseDto> createAccount(@RequestBody AccountRequestDto request){

        Account account = accountService.createAccount(request);
        AccountResponseDto accountResponseDto = new AccountResponseDto(account.getId(),
                account.getAccountNumber(),
                account.getCurrency(),
                account.getBalance());

        return new ResponseEntity<>(accountResponseDto,HttpStatus.CREATED);
    }

    @GetMapping("/{account_id}/holders")
    public ResponseEntity<List<HolderDto>> getAccountHolders(@PathVariable(value = "account_id") Long accountId){
       List<HolderDto> accountHolderList = accountHolderService.findAllHolders(accountId);
       return new ResponseEntity<>(accountHolderList,HttpStatus.OK);
    }

}
