package com.sakib.crm.service;

import com.sakib.crm.dto.LeadDto;

import java.util.Date;
import java.util.List;

public interface LeadService {
//    Spring automatically hame String username me logged-in user ka username dega jab hum saveLead method ko call karenge,
//    isliye hame manually username pass karne ki zarurat nahi hai.
//    Hum simply saveLead method ko call karenge aur
//    Spring Security hame logged-in user ka username provide karega.
    void saveLead(LeadDto dto, String username);
    List<LeadDto> getAllLeads();
    List<LeadDto> getLeadsByEmployee(String username);
    void updateLeadStatus(Long id, String followupStatus, String username);

    void updateFollowupDate(Long id, Date nextFollowupDate, String loggedInUsername);
    void updateLead(LeadDto dto);
    LeadDto getLeadById(Long id);
    void deleteLead(Long id);



    void addNoteToLead(Long leadId, String note);



//    void convertToClient(Long leadId);




}
