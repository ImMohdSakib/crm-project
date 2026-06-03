package com.sakib.crm.service;

import com.sakib.crm.dto.ClientDto;
import com.sakib.crm.dto.LeadDto;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

public interface ClientService {

//    void saveClient(ClientDto dto, String username);

    List<ClientDto> getAllClients();

    List<ClientDto> getClientsByEmployee(String username);

    void toggleStatus(Long id);

//    For admin: update any client; for employee: update only if assigned to them
    ClientDto getClientById(Long id);
    void updateClient(ClientDto dto, String loggedInUsername, boolean isAdmin);


    void saveClient(ClientDto dto, String username);



    void updateFollowupDate(Long id, LocalDateTime nextFollowupDate, String loggedInUsername);


}
