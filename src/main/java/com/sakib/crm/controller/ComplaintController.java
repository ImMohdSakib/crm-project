package com.sakib.crm.controller;

import com.sakib.crm.dto.ComplaintDto;
import com.sakib.crm.repository.ComplaintRepository;
import com.sakib.crm.service.ComplaintService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/complaint")
@RequiredArgsConstructor
public class ComplaintController {

    private final ComplaintService complaintService;
    private final ComplaintRepository complaintRepository;

    // Employee — form
    @GetMapping("/add")
    public String addForm(Model model, Authentication auth) {
        model.addAttribute("complaintDto", new ComplaintDto());
        model.addAttribute("admin");
        return "complaint/add-complaint";
    }

    // Employee — save
    @PostMapping("/save")
    public String save(@ModelAttribute ComplaintDto dto, Authentication auth) {
        complaintService.saveComplaint(dto, auth.getName());
        return "redirect:/complaint/my-complaints?success=true";
    }

    // Employee — my complaints
    @GetMapping("/my-complaints")
    public String myComplaints(Model model, Authentication auth) {
        model.addAttribute("complaints", complaintService.getMyComplaints(auth.getName()));
        model.addAttribute("admin");
        return "complaint/my-complaints";
    }

    // Admin — all complaints
    @GetMapping("/all")
    public String allComplaints(Model model) {
        long pending   = complaintRepository.countByStatus("PENDING");
        long inReview  = complaintRepository.countByStatus("IN_REVIEW");
        long resolved  = complaintRepository.countByStatus("RESOLVED");
        long rejected  = complaintRepository.countByStatus("REJECTED");

        model.addAttribute("complaints", complaintService.getAllComplaints());
        model.addAttribute("pendingCount",  pending);
        model.addAttribute("inReviewCount", inReview);
        model.addAttribute("resolvedCount", resolved);
        model.addAttribute("rejectedCount", rejected);
        model.addAttribute("admin");
        return "complaint/all-complaints";
    }

    // Admin — update status (AJAX)
    @PostMapping("/update-status")
    @ResponseBody
    public String updateStatus(@RequestParam Long id,
                               @RequestParam String status,
                               @RequestParam(required = false) String adminResponse) {
        complaintService.updateStatus(id, status, adminResponse);
        return "ok";
    }
}