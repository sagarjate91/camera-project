package com.cct.camera_project.controller;

import com.cct.camera_project.dto.CameraDto;
import com.cct.camera_project.entity.User;
import com.cct.camera_project.entity.Camera;
import com.cct.camera_project.service.CameraService;
import com.cct.camera_project.service.UserService;
import com.cct.camera_project.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.math.BigDecimal;

@Controller
@RequestMapping("/cameras")
public class CameraController {

    @Autowired
    private CameraService cameraService;

    @Autowired
    private UserService userService;

    @Autowired
    private TransactionService transactionService;

    @GetMapping
    public String listCameras(@RequestParam(value = "search", required = false) String search,
                             @RequestParam(value = "minPrice", required = false) BigDecimal minPrice,
                             @RequestParam(value = "maxPrice", required = false) BigDecimal maxPrice,
                             Model model) {
        if (search != null && !search.trim().isEmpty()) {
            model.addAttribute("cameras", cameraService.searchCameras(search));
            model.addAttribute("search", search);
        } else if (minPrice != null && maxPrice != null) {
            model.addAttribute("cameras", cameraService.getCamerasByPriceRange(minPrice, maxPrice));
            model.addAttribute("minPrice", minPrice);
            model.addAttribute("maxPrice", maxPrice);
        } else {
            model.addAttribute("cameras", cameraService.getAllAvailableCameras());
        }
        return "cameras/list";
    }

    @GetMapping("/{id}")
    public String viewCamera(@PathVariable Long id, Model model) {
        CameraDto camera = cameraService.getCameraById(id);
        if (camera == null) {
            return "redirect:/cameras";
        }
        model.addAttribute("camera", camera);
        return "cameras/view";
    }

    @GetMapping("/add")
    public String addCameraForm(Model model) {
        model.addAttribute("camera", new CameraDto());
        return "cameras/add";
    }

    @PostMapping("/add")
    public String addCamera(@Valid @ModelAttribute("camera") CameraDto cameraDto,
                           BindingResult bindingResult,
                           Model model) {
        if (bindingResult.hasErrors()) {
            return "cameras/add";
        }

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User seller = userService.findByUsername(auth.getName());

        cameraService.addCamera(cameraDto, seller);
        return "redirect:/cameras/my-listings";
    }

    @GetMapping("/my-listings")
    public String myListings(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User seller = userService.findByUsername(auth.getName());

        model.addAttribute("cameras", cameraService.getCamerasBySeller(seller));
        return "cameras/my-listings";
    }

    @GetMapping("/edit/{id}")
    public String editCameraForm(@PathVariable Long id, Model model) {
        CameraDto camera = cameraService.getCameraById(id);
        if (camera == null) {
            return "redirect:/cameras/my-listings";
        }

        // Check if current user is the seller
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = userService.findByUsername(auth.getName());
        if (!camera.getSellerId().equals(currentUser.getId())) {
            return "redirect:/cameras/my-listings";
        }

        model.addAttribute("camera", camera);
        return "cameras/edit";
    }

    @PostMapping("/edit/{id}")
    public String editCamera(@PathVariable Long id,
                           @Valid @ModelAttribute("camera") CameraDto cameraDto,
                           BindingResult bindingResult,
                           Model model) {
        if (bindingResult.hasErrors()) {
            return "cameras/edit";
        }

        cameraService.updateCamera(id, cameraDto);
        return "redirect:/cameras/my-listings";
    }

    @PostMapping("/delete/{id}")
    public String deleteCamera(@PathVariable Long id) {
        // Add authorization check here
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = userService.findByUsername(auth.getName());
        CameraDto camera = cameraService.getCameraById(id);

        if (camera != null && camera.getSellerId().equals(currentUser.getId())) {
            cameraService.deleteCamera(id);
        }

        return "redirect:/cameras/my-listings";
    }

    @PostMapping("/buy/{id}")
    public String buyCamera(@PathVariable Long id,
                          @RequestParam String paymentMethod,
                          @RequestParam(required = false) String notes,
                          Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User buyer = userService.findByUsername(auth.getName());
        Camera camera = cameraService.getCameraEntityById(id);

        if (camera == null || !camera.isAvailable()) {
            model.addAttribute("error", "Camera is not available for purchase");
            return "redirect:/cameras/" + id;
        }

        // Create transaction
        transactionService.createTransaction(camera, buyer, paymentMethod, notes);

        model.addAttribute("success", "Purchase initiated successfully!");
        return "redirect:/transactions/my-purchases";
    }
}
