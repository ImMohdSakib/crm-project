package com.sakib.crm.controller;

import com.sakib.crm.dto.UserDto;
import com.sakib.crm.entity.User;
import com.sakib.crm.repository.UserRepository;
import com.sakib.crm.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/my-profile")
@RequiredArgsConstructor
public class ProfileController {

    private final UserService userService;
    private final UserRepository userRepository;

    // ── Profile page dikhao ──
    @GetMapping
    public String profile(Model model, Authentication auth) {
        String username = auth.getName();

        // Current logged-in user
        User currentUser = userRepository.findByUsernameOrderByIdDesc(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserDto userDto = userService.getByUsername(username);

//        model.addAttribute("admin", currentUser);  // header/sidebar ke liye
        model.addAttribute("user", userDto);        // profile data ke liye

        return "profile/profile"; // ek hi page — role ke basis pe content change hoga
    }

    // ── Profile update ──
    @PostMapping("/update")
    public String updateProfile(@ModelAttribute UserDto dto,
                                @RequestParam(required = false) MultipartFile image,
                                Authentication auth) {
        try {
            userService.updateProfile(dto, auth.getName(), image);
            return "redirect:/my-profile?success=updated";
        } catch (Exception e) {
            return "redirect:/my-profile?error=" + e.getMessage();
        }
    }

    // ── Password change ──
    @PostMapping("/change-password")
    public String changePassword(@RequestParam String oldPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 Authentication auth) {
        if (!newPassword.equals(confirmPassword)) {
            return "redirect:/my-profile?error=Passwords do not match";
        }
        try {
            userService.changePassword(auth.getName(), oldPassword, newPassword);
            return "redirect:/my-profile?success=password";
        } catch (Exception e) {
            return "redirect:/my-profile?error=" + e.getMessage();
        }
    }
}