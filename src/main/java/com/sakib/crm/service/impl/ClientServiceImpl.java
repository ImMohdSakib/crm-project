package com.sakib.crm.service.impl;

import com.sakib.crm.dto.ClientDto;
import com.sakib.crm.dto.LeadDto;
import com.sakib.crm.entity.Client;
import com.sakib.crm.entity.Lead;
import com.sakib.crm.entity.User;
import com.sakib.crm.repository.ClientRepository;
import com.sakib.crm.repository.UserRepository;
import com.sakib.crm.service.ClientService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements ClientService {

    @Autowired
    private final ClientRepository clientRepository;
    @Autowired
    private UserRepository userRepository;




    private ClientDto mapToDto(Client client) {

        ClientDto dto = new ClientDto();

        dto.setId(client.getId());
        dto.setName(client.getName());
        dto.setEmail(client.getEmail());
        dto.setPhone(client.getPhone());
        dto.setCompany(client.getCompany());
        dto.setActive(client.isActive());
        dto.setNotes(client.getNotes());
        dto.setConversionDate(client.getConversionDate());

        dto.setNextFollowupDate(client.getNextFollowupDate());

        dto.setJobTitle(client.getJobTitle());
        dto.setIndustry(client.getIndustry());
        dto.setSource(client.getSource());
        dto.setBudget(client.getBudget());

//        Created By
        if (client.getCreatedBy() != null) {
            dto.setCreatedBy(client.getCreatedBy().getId()); // ✅ ID
            dto.setCreatedByName(client.getCreatedBy().getUsername()); // ✅ Name
        }

        dto.setCreatedAt(client.getCreatedAt());
        dto.setPriority(client.getPriority());


//      assignedEmployeeId bhi set karo — edit form ke liye zaroori hai
        if (client.getAssignedEmployeeId() != null) {
            dto.setAssignedEmployeeId(client.getAssignedEmployeeId().getId());
            dto.setEmployeeName(client.getAssignedEmployeeId().getName());
        }

        // 🔥 Safe null check
        if (client.getAssignedEmployeeId() != null) {
            dto.setEmployeeName(client.getAssignedEmployeeId().getName());
        }

        return dto;
    }

    @Override
    public List<ClientDto> getAllClients() {
        return clientRepository.findAllByOrderByIdDesc()
                .stream()
                .map(this::mapToDto)   // 👈 IMPORTANT
                .toList();
    }

    @Override
    public List<ClientDto> getClientsByEmployee(String username) {
        User user = userRepository.findByUsernameOrderByIdDesc(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return clientRepository.findByAssignedEmployeeIdOrderByIdDesc(user)
                .stream()
                .map(this::mapToDto)
                .toList();

    }

    @Override
    public void toggleStatus(Long id) {

        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client not found"));

        client.setActive(!client.isActive());

        clientRepository.save(client);
    }

    @Override
    public ClientDto getClientById(Long id) {

        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client not found"));

        return mapToDto(client);
    }

    @Override
    public void saveClient(ClientDto dto, String username) {

        // 🔥 Username → User → ID
        User user = userRepository.findByUsernameOrderByIdDesc(username)
                .orElseThrow(() -> new RuntimeException("User not found"));


        Client client = new Client();

        // Basic Info
        client.setName(dto.getName());
        client.setEmail(dto.getEmail());
        client.setPhone(dto.getPhone());
        client.setCompany(dto.getCompany());
        client.setJobTitle(dto.getJobTitle());
        client.setIndustry(dto.getIndustry());
        client.setSource(dto.getSource());
        client.setBudget(dto.getBudget());
        client.setPriority(dto.getPriority());

        client.setCreatedBy(user);

        // Client Details
        client.setActive(true); // naya client default active

        //  Auto set today's date if not provided
        if (dto.getConversionDate() == null) {
            dto.setConversionDate(new Date());
        }
        client.setConversionDate(dto.getConversionDate());

        client.setNextFollowupDate(dto.getNextFollowupDate());

        // Notes
        client.setNotes(dto.getNotes());

        // Employee assign
        User currentUser = userRepository.findByUsernameOrderByIdDesc(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (currentUser.getRole().name().equals("EMPLOYEE")) {
            //  Employee → khud ko assign
            client.setAssignedEmployeeId(currentUser);

        } else {
            //  Admin → selected employee assign karega
            if (dto.getAssignedEmployeeId() != null) {
                User employee = userRepository.findById(dto.getAssignedEmployeeId())
                        .orElseThrow(() -> new RuntimeException("Employee not found"));
                client.setAssignedEmployeeId(employee);
            } else {
                throw new RuntimeException("Please select employee");
            }
        }




        // Lead null rahega — direct add hai
        client.setLead(null);

        clientRepository.save(client);
    }





// Admin can update all fields; Employee can update only followup fields and notes, and only if assigned to them
    @Override
    public void updateClient(ClientDto dto,
                             String loggedInUsername,
                             boolean isAdmin) {

        Client client = clientRepository.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("Client not found"));


        if (!client.isActive() && !isAdmin) {
            throw new RuntimeException("Inactive client cannot be modified");
        }

        // 🔥 ADMIN CASE
        if (isAdmin) {

            client.setName(dto.getName());
            client.setEmail(dto.getEmail());
            client.setPhone(dto.getPhone());
            client.setCompany(dto.getCompany());
            client.setActive(dto.isActive());
            client.setNotes(dto.getNotes());


            client.setNextFollowupDate(dto.getNextFollowupDate());
            client.setJobTitle(dto.getJobTitle());
            client.setIndustry(dto.getIndustry());
            client.setSource(dto.getSource());
            client.setBudget(dto.getBudget());

            // Re-assign employee if changed
            if (dto.getAssignedEmployeeId() != null) {
                User emp = userRepository.findById(dto.getAssignedEmployeeId())
                        .orElseThrow(() -> new RuntimeException("Employee not found"));
                client.setAssignedEmployeeId(emp);
            }
        }

        // 🔥 EMPLOYEE CASE
        else {

            // Check employee owns this client
            if (client.getAssignedEmployeeId() == null ||
                    !client.getAssignedEmployeeId()
                            .getUsername()
                            .equals(loggedInUsername)) {

                throw new RuntimeException("You are not allowed to edit this client");
            }

            client.setNextFollowupDate(dto.getNextFollowupDate());
            client.setNotes(dto.getNotes());
        }

        clientRepository.save(client);
    }



    @Override
    @Transactional
    public void updateFollowupDate(Long id, LocalDateTime nextFollowupDate, String loggedInUsername) {

        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lead not found"));

        // 🔐 Security Check (Only assigned employee or admin)
//        if (!lead.getAssignedEmployeeId().getUsername().equals(loggedInUsername)) {
//            throw new RuntimeException("You are not authorized to update this lead");
//        }

        client.setNextFollowupDate(nextFollowupDate);

        clientRepository.save(client);
    }











}
