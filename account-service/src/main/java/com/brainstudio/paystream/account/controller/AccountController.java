package com.brainstudio.paystream.account.controller;

import com.brainstudio.paystream.account.dto.DebitBody;
import com.brainstudio.paystream.account.dto.DebitRequest;
import com.brainstudio.paystream.account.dto.DebitResponse;
import com.brainstudio.paystream.account.model.AccountLedger;
import com.brainstudio.paystream.account.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PostMapping("/{accountId}/debits")
    public ResponseEntity<DebitResponse> debit(@PathVariable("accountId") Long accountId,
                                               @RequestHeader("Idempotency-Key") String transactionId,
                                               @RequestBody DebitBody debitBody){

        DebitRequest debitRequest =new DebitRequest(accountId,transactionId,debitBody.amount());

        AccountLedger accountLedgerResponse = accountService.debit(debitRequest);

        DebitResponse debitResponse =new DebitResponse(accountLedgerResponse.getId(),
        accountId,
        accountLedgerResponse.getAmount(),
        accountLedgerResponse.getTransactionType(), accountLedgerResponse.getTimeStamp());

        return new ResponseEntity<>(debitResponse, HttpStatus.CREATED);
    }
}
