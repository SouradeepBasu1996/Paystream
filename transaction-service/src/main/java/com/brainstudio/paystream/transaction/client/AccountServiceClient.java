package com.brainstudio.paystream.transaction.client;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class AccountServiceClient {

    private final RestClient accountServiceRestClient;

    public DebitResult debit(String accountNumber, BigDecimal amount, String transactionId, String jwt) {
        try {
            accountServiceRestClient.post()
                    .uri("/accounts/{id}/debits", accountNumber)
                    .header("Idempotency-Key", transactionId)
                    .header("Authorization", "Bearer " + jwt)
                    .body(new DebitBody(amount))
                    .retrieve()
                    .toBodilessEntity();
            return DebitResult.SUCCESS;
        } catch (HttpClientErrorException.Conflict e) {
            return DebitResult.INSUFFICIENT_FUNDS;   // 409
        } catch (HttpClientErrorException.NotFound e) {
            return DebitResult.ACCOUNT_NOT_FOUND;      // 404
        }catch (Exception e){
            return DebitResult.ERROR;
        }
    }

    public CreditResult credit(String accountNumber, BigDecimal amount, String transactionId, String jwt) {
        try {
            accountServiceRestClient.post()
                    .uri("/accounts/{id}/credits", accountNumber)
                    .header("Idempotency-Key", transactionId)
                    .header("Authorization", "Bearer " + jwt)
                    .body(new CreditBody(amount))
                    .retrieve()
                    .toBodilessEntity();
            return CreditResult.SUCCESS;
        } catch (HttpClientErrorException.NotFound e) {
            return CreditResult.ACCOUNT_NOT_FOUND;
        } catch (Exception e) {
            return CreditResult.ERROR;
        }
    }
}
