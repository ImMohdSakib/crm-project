package com.sakib.crm.service;

import com.sakib.crm.dto.*;
import java.util.List;

public interface AssignmentConversationService {
//    List<ConversationMessageDto> getConversation(Long assignmentId);
//    void saveAdminNote(Long assignmentId, String note, String username);
//    void saveEmployeeNote(Long assignmentId, String note, String username);


    List<ConversationMessageDto> getConversation(Long assignmentId);
    ConversationMessageDto saveAdminNote(Long assignmentId, String note, String username);
    ConversationMessageDto saveEmployeeNote(Long assignmentId, String note, String username);
}
