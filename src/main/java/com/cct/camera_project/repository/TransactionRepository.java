package com.cct.camera_project.repository;

import com.cct.camera_project.entity.Transaction;
import com.cct.camera_project.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByBuyer(User buyer);

    List<Transaction> findByStatus(Transaction.TransactionStatus status);

    List<Transaction> findByCameraSeller(User seller);
}
