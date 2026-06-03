package com.sakib.crm.service.impl;

import com.sakib.crm.dto.LeadDto;
import com.sakib.crm.entity.Client;
import com.sakib.crm.entity.Lead;
import com.sakib.crm.entity.User;
import com.sakib.crm.repository.ClientRepository;
import com.sakib.crm.repository.LeadRepository;
import com.sakib.crm.repository.UserRepository;
import com.sakib.crm.service.LeadService;
import com.sakib.crm.service.NotificationService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LeadServiceImpl implements LeadService {
    private final LeadRepository leadRepository;
    private final UserRepository userRepository;
    private final ClientRepository clientRepository;
    @Autowired
    private NotificationService notificationService;



    @Override
    public void saveLead(LeadDto dto, String username)
    {

        Lead lead = new Lead();

        // Basic Info
        lead.setName(dto.getName());
        lead.setEmail(dto.getEmail());
        lead.setPhone(dto.getPhone());
        lead.setCompany(dto.getCompany());
        lead.setJobTitle(dto.getJobTitle());
        lead.setIndustry(dto.getIndustry());
        lead.setSource(dto.getSource());
        lead.setBudget(dto.getBudget());

        // Lead Details
        lead.setPriority(dto.getPriority());
        lead.setFollowupStatus(dto.getFollowupStatus());
        lead.setNext_followup_date(dto.getNextFollowupDate());
        lead.setNotes(dto.getNotes());

        // createdBy — Spring Security se aata hai
        lead.setCreatedBy(username);

        // Employee assign
        if (dto.getEmployeeId() != null) {
            User employee = userRepository.findById(dto.getEmployeeId())
                    .orElseThrow(() -> new RuntimeException("Employee not found"));
            lead.setAssignedEmployeeId(employee);
        }



        leadRepository.save(lead);
        // ── Assigned employee ko notify karo
        if (lead.getAssignedEmployeeId() != null) {
            notificationService.send(
                    lead.getAssignedEmployeeId().getUsername(),
                    "New Lead Assigned",
                    "Aapko ek naya lead assign hua hai: " + lead.getName()
                            + " (" + lead.getCompany() + ")",
                    "LEAD",
                    "/leads/view/" + lead.getId()
            );
        }
    }

    private LeadDto mapToDto(Lead lead) {

        LeadDto dto = new LeadDto();

        dto.setId(lead.getId());
        dto.setName(lead.getName());
        dto.setEmail(lead.getEmail());
        dto.setPhone(lead.getPhone());
        dto.setCompany(lead.getCompany());
        dto.setJobTitle(lead.getJobTitle());
        dto.setIndustry(lead.getIndustry());
        dto.setSource(lead.getSource());
        dto.setBudget(lead.getBudget());
        dto.setPriority(lead.getPriority());
        dto.setFollowupStatus(lead.getFollowupStatus());
        dto.setConversionDate(lead.getConversion_date());
        dto.setNotes(lead.getNotes());
        dto.setNextFollowupDate(lead.getNext_followup_date());

        dto.setCreatedBy(lead.getCreatedBy());
        dto.setCreatedAt(lead.getCreatedAt());
        dto.setUpdatedAt(lead.getUpdatedAt());

        // Lead entity me assignedEmployeeId ek pura User object hai.
        // Isliye pehle null check karte hain, phir usme se id aur name nikalte hain.
        if (lead.getAssignedEmployeeId() != null) {
            dto.setEmployeeId(lead.getAssignedEmployeeId().getId());
            dto.setEmployeeName(lead.getAssignedEmployeeId().getName());
        }

        return dto;
    }


    @Override
    public List<LeadDto> getAllLeads() {
        return leadRepository.findAllByOrderByIdDesc()
                .stream()
                .map(this::mapToDto)   // 👈 IMPORTANT
                .toList();
    }

    @Override
    public List<LeadDto> getLeadsByEmployee(String username) {
        User user = userRepository.findByUsernameOrderByIdDesc(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return leadRepository.findByAssignedEmployeeIdOrderByIdDesc(user)
                .stream()
                .map(this::mapToDto)
                .toList();

    }

    @Override
    public void updateLeadStatus(Long id, String followupStatus, String username) {

        User user = userRepository.findByUsernameOrderByIdDesc(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Lead lead = leadRepository.findById(id)
                        .orElseThrow(() -> new RuntimeException("Lead not found"));

        //  Agar already converted hai to status change allow nahi
        if (lead.getClient() != null && !followupStatus.equals("CONVERTED")) {
            throw new RuntimeException("Converted lead status cannot be changed");
        }

        lead.setFollowupStatus(followupStatus);

        if (followupStatus.equals("CONVERTED")) {

            lead.setConversion_date(new Date());
            lead.setNext_followup_date(null);

            //  Check karo client already bana ya nahi
            boolean clientExists = clientRepository.existsByLead(lead);

            if (!clientExists) {

                Client client = new Client();

                client.setName(lead.getName());
                client.setEmail(lead.getEmail());
                client.setPhone(lead.getPhone());
                client.setCompany(lead.getCompany());
                client.setJobTitle(lead.getJobTitle());
                client.setIndustry(lead.getIndustry());
                client.setSource(lead.getSource());
                client.setBudget(lead.getBudget());
                client.setConversionDate(new Date());
                client.setNotes(lead.getNotes());

                client.setCreatedBy(user);

//                System.out.println(lead.getPriority());
                client.setPriority(lead.getPriority());

                client.setAssignedEmployeeId(lead.getAssignedEmployeeId());
                client.setLead(lead);

                clientRepository.save(client);
            }
        } else {
            lead.setConversion_date(null);
        }



        leadRepository.save(lead);

        // ── CONVERTED hone par employee ko notify karo
        if ("CONVERTED".equals(followupStatus) && lead.getAssignedEmployeeId() != null) {
            notificationService.send(
                    lead.getAssignedEmployeeId().getUsername(),
                    "Lead Converted!",
                    lead.getName() + " ka lead convert hokar client ban gaya.",
                    "LEAD",
                    "/leads/view/" + lead.getId()
            );
        }
    }





    @Override
    @Transactional
    public void updateFollowupDate(Long id, Date nextFollowupDate, String loggedInUsername) {

        Lead lead = leadRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lead not found"));

        // 🔐 Security Check (Only assigned employee or admin)
//        if (!lead.getAssignedEmployeeId().getUsername().equals(loggedInUsername)) {
//            throw new RuntimeException("You are not authorized to update this lead");
//        }

        lead.setNext_followup_date(nextFollowupDate);

        leadRepository.save(lead);
    }


//For updateLead method, hum LeadDto me se id nikal kar Lead entity ko database se fetch karenge,
// phir Lead entity ke andar jo bhi fields update karne hai, unko LeadDto se set karenge,
// aur finally updated Lead entity ko database me save kar denge.

//    ye method single lead show page ke liye bhi use hoga,
//    jaha hame ek lead ka pura details dikhana hai,
//    isliye is method me bhi mapToDto method ka use karenge, taki Lead entity ko LeadDto me convert kar sake.
    @Override
    public LeadDto getLeadById(Long id) {
        Lead lead = leadRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lead not found"));

        return mapToDto(lead);
    }

    @Override
    public void updateLead(LeadDto dto) {

        Lead lead = leadRepository.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("Lead not found"));

        // Basic Info
        lead.setName(dto.getName());
        lead.setEmail(dto.getEmail());
        lead.setPhone(dto.getPhone());
        lead.setCompany(dto.getCompany());
        lead.setJobTitle(dto.getJobTitle());
        lead.setIndustry(dto.getIndustry());
        lead.setSource(dto.getSource());
        lead.setBudget(dto.getBudget());

        // Lead Details
        lead.setPriority(dto.getPriority());
        lead.setFollowupStatus(dto.getFollowupStatus());
        lead.setNext_followup_date(dto.getNextFollowupDate());
        lead.setNotes(dto.getNotes());


        if (dto.getEmployeeId() != null) {
            User employee = userRepository.findById(dto.getEmployeeId())
                    .orElseThrow(() -> new RuntimeException("Employee not found"));
            lead.setAssignedEmployeeId(employee);
        } else {
            lead.setAssignedEmployeeId(null);
        }

        // IMPORTANT PART
        // Agar lead converted hai aur client exist karta hai
        if ("CONVERTED".equals(lead.getFollowupStatus())
                && lead.getClient() != null) {

            Client client = lead.getClient();

            client.setName(dto.getName());
            client.setEmail(dto.getEmail());
            client.setPhone(dto.getPhone());
            client.setCompany(dto.getCompany());

            if (dto.getEmployeeId() != null) {
                User employee = userRepository.findById(dto.getEmployeeId())
                        .orElseThrow(() -> new RuntimeException("Employee not found"));
                client.setAssignedEmployeeId(employee);
            } else {
                client.setAssignedEmployeeId(null);
            }

            clientRepository.save(client);
        }

        leadRepository.save(lead);
    }

    @Override
    public void deleteLead(Long id) {
        leadRepository.deleteById(id);
    }

    @Override
    public void addNoteToLead(Long leadId, String note) {

        Optional<Lead> optionalLead = leadRepository.findById(leadId);

        if (optionalLead.isPresent()) {
            Lead lead = optionalLead.get();
            lead.setNotes(note);
            leadRepository.save(lead);
        }
    }




}

