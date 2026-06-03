package com.sakib.crm.controller;

import com.sakib.crm.dto.AssignmentDto;
import com.sakib.crm.entity.Assignment;
import com.sakib.crm.entity.User;
import com.sakib.crm.service.AssignmentService;
import com.sakib.crm.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalControllerAdvice {
//Sidebar me link active karte time current URI ke hisab se active class add karne ke liye


    @Autowired
    private UserService userService;

    @Autowired
    private AssignmentService assignmentService;

    @ModelAttribute
    public void addCommonAttributes(HttpServletRequest request,
                                    Model model,
                                    Authentication auth) {
        // currentURI
        model.addAttribute("currentURI", request.getRequestURI());

        // admin object
        if (auth != null && auth.isAuthenticated()) {
            User user = userService.findByUsername(auth.getName());
            model.addAttribute("admin", user);




            // nearest deadline
            Assignment nearest =
                    assignmentService.getNearestDeadlineForUser(user);

            AssignmentDto nearestDto =
                    nearest != null
                            ? assignmentService.mapToDto(nearest)
                            : null;

            model.addAttribute("nearestDeadline", nearestDto);




        }
    }
}