package com.sakib.crm.service;

import com.sakib.crm.dto.EmployeeDto;
import com.sakib.crm.dto.LeaveDto;
import com.sakib.crm.dto.UserDto;
import com.sakib.crm.entity.Role;
import com.sakib.crm.entity.User;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface UserService {

    User findByUsername(String username);

    void registerUser(UserDto userDto, MultipartFile image) throws IOException;

    List<UserDto> getAllByRole(Role role);

    User getUserById(Long id);

    void updateUser(User updatedUser, MultipartFile image) throws IOException;

    void deleteUser(Long id);

    boolean isUsernameAvailable(String username);

    boolean isEmailAvailable(String email);

//    List<UserDto> getAllEmployees();
    List<EmployeeDto> getAllEmployees();

    UserDto getByUsername(String username);
    void updateProfile(UserDto dto, String username, MultipartFile image) throws Exception;
    void changePassword(String username, String oldPassword, String newPassword) throws Exception;

    void deleteById(Long id);

    void updateActiveStatus(Long id, boolean isActive);

    void saveEmployee(UserDto dto, String adminUsername, MultipartFile image);
}
