package com.brainstudio.paystream.account.repository;

import com.brainstudio.paystream.account.model.AccountHolder;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AccountHolderRepository extends JpaRepository<AccountHolder, Long> {


    @EntityGraph(attributePaths = "customer")
    List<AccountHolder> findByAccount_Id(Long accountId);

    @Query("SELECT ah FROM AccountHolder ah JOIN FETCH ah.customer WHERE ah.account.id = :accountNumber")
    List<AccountHolder> findByAccountIdWithCustomer(@Param("accountNumber") Long accountId);
}
