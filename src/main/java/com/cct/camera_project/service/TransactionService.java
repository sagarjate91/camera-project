package com.cct.camera_project.service;

import com.cct.camera_project.entity.Camera;
import com.cct.camera_project.entity.Transaction;
import com.cct.camera_project.entity.User;
import com.cct.camera_project.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private CameraService cameraService;

    public Transaction createTransaction(Camera camera, User buyer, String paymentMethod, String notes) {
        Transaction transaction = new Transaction();
        transaction.setCamera(camera);
        transaction.setBuyer(buyer);
        transaction.setPrice(camera.getPrice());
        transaction.setPaymentMethod(paymentMethod);
        transaction.setNotes(notes);
        transaction.setStatus(Transaction.TransactionStatus.PENDING);

        return transactionRepository.save(transaction);
    }

    public Transaction completeTransaction(Long transactionId) {
        Transaction transaction = transactionRepository.findById(transactionId).orElse(null);
        if (transaction != null) {
            transaction.setStatus(Transaction.TransactionStatus.COMPLETED);
            cameraService.markCameraAsSold(transaction.getCamera().getId());
            return transactionRepository.save(transaction);
        }
        return null;
    }

    public Transaction cancelTransaction(Long transactionId) {
        Transaction transaction = transactionRepository.findById(transactionId).orElse(null);
        if (transaction != null) {
            transaction.setStatus(Transaction.TransactionStatus.CANCELLED);
            return transactionRepository.save(transaction);
        }
        return null;
    }

    @Transactional(readOnly = true)
    public List<Transaction> getTransactionsByBuyer(User buyer) {
        return transactionRepository.findByBuyer(buyer);
    }

    @Transactional(readOnly = true)
    public List<Transaction> getTransactionsBySeller(User seller) {
        return transactionRepository.findByCameraSeller(seller);
    }

    @Transactional(readOnly = true)
    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Transaction getTransactionById(Long id) {
        return transactionRepository.findById(id).orElse(null);
    }
}
