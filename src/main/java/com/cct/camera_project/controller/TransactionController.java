package com.cct.camera_project.controller;

import com.cct.camera_project.entity.User;
import com.cct.camera_project.service.CameraService;
import com.cct.camera_project.service.TransactionService;
import com.cct.camera_project.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/transactions")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private UserService userService;

    @GetMapping("/my-purchases")
    public String myPurchases(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User buyer = userService.findByUsername(auth.getName());

        model.addAttribute("transactions", transactionService.getTransactionsByBuyer(buyer));
        return "transactions/my-purchases";
    }

    @GetMapping("/my-sales")
    public String mySales(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User seller = userService.findByUsername(auth.getName());

        model.addAttribute("transactions", transactionService.getTransactionsBySeller(seller));
        return "transactions/my-sales";
    }

    @PostMapping("/complete/{id}")
    public String completeTransaction(@PathVariable Long id) {
        transactionService.completeTransaction(id);
        return "redirect:/transactions/my-sales";
    }

    @PostMapping("/cancel/{id}")
    public String cancelTransaction(@PathVariable Long id) {
        transactionService.cancelTransaction(id);
        return "redirect:/transactions/my-purchases";
    }
}
