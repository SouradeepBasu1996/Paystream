package com.brainstudio.paystream.transaction.controller;

import com.brainstudio.paystream.transaction.dto.PaymentRequest;
import com.brainstudio.paystream.transaction.dto.PaymentResponse;
import com.brainstudio.paystream.transaction.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping
    public ResponseEntity<PaymentResponse> transaction(@RequestBody PaymentRequest paymentRequest,
                                      @RequestHeader("Idempotency-Key") String idempotencyKey,
                                      @RequestHeader("Authorization") String authHeader){
        String jwt = authHeader.substring(7);
        PaymentResponse paymentResponse = transactionService.initatePayment(paymentRequest,idempotencyKey,jwt);
        return new ResponseEntity<PaymentResponse>(paymentResponse,HttpStatus.CREATED);
    }
}
