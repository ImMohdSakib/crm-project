package com.sakib.crm.controller;

import com.sakib.crm.dto.AssignmentDto;
import com.sakib.crm.dto.ClientDto;
import com.sakib.crm.entity.Role;
import com.sakib.crm.entity.User;
import com.sakib.crm.repository.ClientRepository;
import com.sakib.crm.repository.UserRepository;
import com.sakib.crm.service.ClientService;
import com.sakib.crm.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Controller
@RequestMapping("/client")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;
    private final UserService userService;
    private final ClientRepository clientRepository;
    @Autowired
    private UserRepository userRepository;



    // LIST......................................................
    @GetMapping("/list")
    public String listClients() {
        return "client/client-list";
    }

//  Client List JSON API (  Admin gets all, Employee gets their clients)
//    ✔ Ye /client/api se JSON return karega.
        @GetMapping("/api")
    @ResponseBody
    public List<ClientDto> getClientsApi(Authentication auth) {

        boolean isAdmin = auth.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin) {
            return clientService.getAllClients();
        } else {
            return clientService.getClientsByEmployee(auth.getName());
        }
    }


    // ClientController mein add karo
    @GetMapping("/add")
    public String addClientForm(Model model, Authentication auth) {
        model.addAttribute("clientDto", new ClientDto());
        model.addAttribute("employees", userService.getAllEmployees());
        User admin = userService.findByUsername(auth.getName());
        model.addAttribute("admin", admin);
        return "client/add-client";
    }



    @PostMapping("/save")
    public String saveClient(@Valid @ModelAttribute("clientDto") ClientDto dto,
                             BindingResult result,
                             Model model,
                             Authentication auth) {

        if (result.hasErrors()) {

            model.addAttribute("employees", userService.getAllEmployees());
            return "client/add-client";
        }

        clientService.saveClient(dto, auth.getName());
        return "redirect:/client/list";
    }


    @PostMapping("/toggle-status")
    public ResponseEntity<?> toggleClientStatus(@RequestParam Long id) {
        clientService.toggleStatus(id);
        return ResponseEntity.ok().build();
    }




    @GetMapping("/edit/{id}")
    public String editClient(@PathVariable Long id,
                             Authentication auth,
                             Model model) {

        ClientDto dto = clientService.getClientById(id);

        boolean isAdmin = auth.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));


        //        Current Logged-in User
        User loggedInUser = userRepository.findByUsernameOrderByIdDesc(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        ClientDto client = clientService.getClientById(id);
//        SECURITY CHECK
        boolean isAnAdmin = loggedInUser.getRole() == Role.ADMIN;
        if (!isAnAdmin) {
            return "redirect:/client/list?error=unauthorized";
            // Ya ek custom error page return kar sakte ho
        }



        model.addAttribute("employees", userService.getAllEmployees());
        model.addAttribute("client", dto);
        model.addAttribute("isAdmin", isAdmin);

        return "client/client-edit";
    }

    @PostMapping("/update")
    public String updateClient(@ModelAttribute ClientDto dto,
                               Authentication auth, RedirectAttributes redirectAttributes) {

        boolean isAdmin = auth.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        clientService.updateClient(dto, auth.getName(), isAdmin);
        redirectAttributes.addFlashAttribute("successMessage", "Client updated successfully!");


        return "redirect:/client/list";
    }



// Update Follow-up Date API (AJAX ke liye)
    @PostMapping("/update-followup-date")
    public ResponseEntity<?> updateFollowupDate(
            @RequestParam Long id,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime nextFollowupDate,
            Authentication authentication) {

        clientService.updateFollowupDate(
                id,
                nextFollowupDate,
                authentication.getName()
        );

        return ResponseEntity.ok().build();
    }






    @PostMapping("/delete/{id}")
    @ResponseBody
    public ResponseEntity<?> deleteClient(@PathVariable Long id) {

        clientRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }




    @PostMapping("/delete-from-view/{id}")
    public String deleteClientFromViewPage(@PathVariable Long id) {

        clientRepository.deleteById(id);
        return "redirect:/client/list";
    }



    @GetMapping("/view/{id}")
    public String viewClient(@PathVariable Long id, Model model) {

        ClientDto clientDto = clientService.getClientById(id);

        if (clientDto == null) {
            model.addAttribute("message", "Client with ID " + id + " not found");
            return "error/404";   // ya jo bhi error page hai
        }

        model.addAttribute("clientDto", clientDto);

        // Debug ke liye (production mein hata dena)
//        System.out.println("Client ID: " + id + " | Created By: " + clientDto.getCreatedBy());

        return "client/client-view";
    }




}
