package com.heliodlf.personal_finance_api.repository;

import com.heliodlf.personal_finance_api.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository  extends JpaRepository<Transaction, Long> {

}
