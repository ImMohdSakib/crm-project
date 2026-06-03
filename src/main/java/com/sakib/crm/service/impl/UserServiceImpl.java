package com.sakib.crm.service.impl;

import com.sakib.crm.dto.EmployeeDto;
import com.sakib.crm.dto.UserDto;
import com.sakib.crm.entity.Role;
import com.sakib.crm.entity.User;
import com.sakib.crm.repository.UserRepository;
import com.sakib.crm.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class UserServiceImpl implements UserService, UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ImageService imageService;
// Notes: LoadUserByUsername
    /*
    ✔ (loadUserByUsername) Ye method UserDetailsService interface ka mandatory method hai.

    ✔ Spring Security login ke waqt automatically call karta hai.

    ✔ Agar user nahi milta to login fail ho jata hai.

    ✔ Role ke basis par access control hota hai.

    ✔ Ye Spring Security aur database ke beech bridge ka kaam karta hai.
*/
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsernameOrderByIdDesc(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPassword())
                .roles(user.getRole().name())
                .disabled(!user.isActive())  // Inactive user login nhi kar payega...
                .build();
    }



    private UserDto mapToDto(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setDob(user.getDob());
        dto.setGender(user.getGender());
        dto.setActive(user.isActive());


        if (user.getRole() != null) {
            dto.setRole(user.getRole().name());
        }        dto.setImageUrl(user.getImageUrl());
        return dto;
    }

//      ========================
//      COMMON METHODS
//      ========================
    @Override
    public User findByUsername(String username) {
        return userRepository.findByUsernameOrderByIdDesc(username).orElse(null);
    }

//    Add Admin
    @Override
    @Transactional
    public void registerUser(UserDto userDto, MultipartFile image) throws IOException {
        if (userRepository.existsByUsername(userDto.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (userRepository.existsByEmail(userDto.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }
        // Add role validation if needed (e.g., can't register ADMIN if not admin)
        User user = new User();
        user.setName(userDto.getName());
        user.setUsername(userDto.getUsername());
        user.setDob(userDto.getDob());
        user.setEmail(userDto.getEmail());
        user.setGender(userDto.getGender());
        user.setPassword(passwordEncoder.encode(userDto.getPassword()));
        user.setRole(Role.ADMIN);
        if (image != null && !image.isEmpty()) {
            String imageUrl = imageService.saveUserImage(image);
            user.setImageUrl(imageUrl);
        }
        user.setActive(true);
        userRepository.save(user);
    }


//    Register Employee
@Override
public void saveEmployee(UserDto dto, String adminUsername, MultipartFile image) {

    User admin = userRepository.findByUsernameOrderByIdDesc(adminUsername)
            .orElseThrow(() -> new RuntimeException("Admin not found"));

    String imageUrl = null;

    if (image != null && !image.isEmpty()) {
        try {
            imageUrl = imageService.saveUserImage(image);
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload image", e);
        }
    }
//  Builder use krne ke liye Entity me @Builder annotation lagana padega...
    User employee = User.builder()
            .name(dto.getName())
            .dob(dto.getDob())
            .username(dto.getUsername())
            .email(dto.getEmail())
            .gender(dto.getGender())
            .password(passwordEncoder.encode(dto.getPassword()))
            .role(Role.EMPLOYEE)
            .isActive(true)
            .createdBy(admin.getUsername())
            .imageUrl(imageUrl)
            .build();

    userRepository.save(employee);
}



    @Override
    public List<UserDto> getAllByRole(Role role) {
        return userRepository.findByRoleOrderByIdDesc(role)
                .stream()
                .map(this::mapToDto)
                .toList();
    }

    @Override
    public User getUserById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

//    This method updates both Admin and Employee...
    @Override
    @Transactional
    public void updateUser(User updatedUser, MultipartFile image) throws IOException {
        User admin = getUserById(updatedUser.getId());
        admin.setName(updatedUser.getName());
        admin.setUsername(updatedUser.getUsername());
        admin.setDob(updatedUser.getDob());
        admin.setEmail(updatedUser.getEmail());
        admin.setGender(updatedUser.getGender());
        if (image != null && !image.isEmpty()) {
            if (admin.getImageUrl() != null) {
                imageService.deleteImage(admin.getImageUrl());
            }
            String newImageUrl = imageService.saveUserImage(image);
            admin.setImageUrl(newImageUrl);
        }
        userRepository.save(admin);
    }







    @Override
    @Transactional
    public void deleteUser(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // IMAGE DELETE
        if (user.getImageUrl() != null) {

            try {
                imageService.deleteImage(user.getImageUrl());
            } catch (IOException e) {
                throw new RuntimeException("Failed to delete image", e);
            }
        }

        // USER DELETE
        userRepository.delete(user);
    }






    @Override
    public boolean isUsernameAvailable(String username) {
        return !userRepository.existsByUsername(username);
    }

    @Override
    public boolean isEmailAvailable(String email) {
        return !userRepository.existsByEmail(email);
    }


    //  Note: Ye DTO EmployeeDropDown ke liye hai, jab ham koi naya lead add karte hai
//  To ek employee ko assign krte hai ye uske liye hai..
//  Add lead me iska use ho rha hai...
    @Override
    public List<EmployeeDto> getAllEmployees() {

        List<User> employees = userRepository.findByRole(Role.EMPLOYEE);

        return employees.stream()
                .map(user -> new EmployeeDto(
                        user.getId(),
                        user.getName(),
                        user.getEmail()
                ))
                .toList();
    }



    @Override
    public void updateActiveStatus(Long id, boolean isActive){

        User user = userRepository.findById(id).orElseThrow();
        user.setActive(isActive);
        userRepository.save(user);
    }



    @Override
    public UserDto getByUsername(String username) {
        User user = userRepository.findByUsernameOrderByIdDesc(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return mapToDto(user);
    }

//    @Override
//    public void deleteById(Long id) {
//        userRepository.deleteById(id);
//    }


    @Override
    @Transactional
    public void deleteById(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // IMAGE DELETE
        if (user.getImageUrl() != null) {

            try {
                imageService.deleteImage(user.getImageUrl());
            } catch (IOException e) {
                throw new RuntimeException("Failed to delete image", e);
            }
        }

        // USER DELETE
        userRepository.delete(user);
    }


    @Override
    public void updateProfile(UserDto dto, String username, MultipartFile image) throws Exception {
        User user = userRepository.findByUsernameOrderByIdDesc(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Basic info update
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setDob(dto.getDob());
        user.setGender(dto.getGender());

        // Image upload (agar nai image aayi)
        if (image != null && !image.isEmpty()) {

            //  OLD IMAGE DELETE
            if (user.getImageUrl() != null) {
                imageService.deleteImage(user.getImageUrl());
            }

            //  NEW IMAGE SAVE
            String savedPath = imageService.saveUserImage(image);
            user.setImageUrl(savedPath);
        }



        userRepository.save(user);
    }



    @Override
    public void changePassword(String username, String oldPassword, String newPassword) throws Exception {
        User user = userRepository.findByUsernameOrderByIdDesc(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Old password verify karo
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new Exception("Old password is incorrect!");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

}