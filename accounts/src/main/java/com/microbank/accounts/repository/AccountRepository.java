package com.microbank.accounts.repository;

import com.microbank.accounts.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

    // an explicit query is needed because the id property of Customer is customerId, not id
    @Query("SELECT a FROM Account a JOIN FETCH a.customer c WHERE c.customerId = :customerId")
    List<Account> findByCustomerId(@Param("customerId") Long customerId);
}
