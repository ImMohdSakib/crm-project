package com.sakib.crm.repository;

import com.sakib.crm.dto.UserDto;
import com.sakib.crm.entity.Assignment;
import com.sakib.crm.entity.Project;
import com.sakib.crm.entity.Role;
import com.sakib.crm.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsernameOrderByIdDesc(String username);
    List<User> findByRoleOrderByIdDesc(Role role);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    List<User> findByRole(Role role);
    List<User> findAllByRole(Role role);
    long countByRole(Role role);

//    @Query("SELECT u FROM User u WHERE SUBSTRING(u.dob, 6, 2) = :month")
//    List<User> findByDobMonth(@Param("month") String month);


//    For Employee Dashboard - Birthday Card
//    @Query("SELECT u FROM User u WHERE SUBSTRING(u.dob, 6, 2) = :month AND SUBSTRING(u.dob, 9, 2) = :day")
//    List<User> findTodaysBirthdays(@Param("month") String month,
//                               @Param("day") String day);



}