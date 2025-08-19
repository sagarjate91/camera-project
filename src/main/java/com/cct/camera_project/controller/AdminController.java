package com.cct.camera_project.controller;

import com.cct.camera_project.service.CameraService;
import com.cct.camera_project.service.TransactionService;
import com.cct.camera_project.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private CameraService cameraService;

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private UserService userService;

    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {
        model.addAttribute("totalCameras", cameraService.getAllAvailableCameras().size());
        model.addAttribute("totalTransactions", transactionService.getAllTransactions().size());
        return "admin/dashboard";
    }

    @GetMapping("/cameras")
    public String manageCameras(Model model) {
        model.addAttribute("cameras", cameraService.getAllAvailableCameras());
        return "admin/cameras";
    }

    @GetMapping("/transactions")
    public String manageTransactions(Model model) {
        model.addAttribute("transactions", transactionService.getAllTransactions());
        return "admin/transactions";
    }

    @PostMapping("/cameras/delete/{id}")
    public String deleteCamera(@PathVariable Long id) {
        cameraService.deleteCamera(id);
        return "redirect:/admin/cameras";
    }

    @PostMapping("/transactions/complete/{id}")
    public String completeTransaction(@PathVariable Long id) {
        transactionService.completeTransaction(id);
        return "redirect:/admin/transactions";
    }

    @PostMapping("/transactions/cancel/{id}")
    public String cancelTransaction(@PathVariable Long id) {
        transactionService.cancelTransaction(id);
        return "redirect:/admin/transactions";
    }
}
