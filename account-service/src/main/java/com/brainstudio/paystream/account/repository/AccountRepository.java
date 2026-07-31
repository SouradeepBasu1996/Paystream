package com.brainstudio.paystream.account.repository;

import com.brainstudio.paystream.account.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

    @Modifying
    @Query("UPDATE Account a SET a.balance = a.balance - :amount " +
            "WHERE a.id = :id AND a.balance >= :amount")
    int debit(@Param("id") Long id, @Param("amount") BigDecimal amount);

    @Modifying
    @Query("UPDATE Account a SET a.balance = a.balance + :amount " +
            "WHERE a.id = :id")
    int credit(@Param("id") Long id, @Param("amount") BigDecimal amount);

}
