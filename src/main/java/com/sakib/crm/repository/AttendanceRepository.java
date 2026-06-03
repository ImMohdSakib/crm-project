package com.sakib.crm.repository;

import com.sakib.crm.entity.Attendance;
import com.sakib.crm.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    // 1. Kis bhi employee ka pura history lana (User object ke basis pe)
    List<Attendance> findByUser(User user);

    // 2. Kis bhi employee ka history uski ID (userId) ke basis pe lana (More efficient)
    List<Attendance> findByUserId(Long userId);

    // 3. Specific date pe sabhi employees ka attendance lana (e.g., Aaj ka data)
    List<Attendance> findByAttendanceDate(LocalDate date);

    // 4. Check karna ki employee ne aaj ka attendance mark kiya ya nahi
    // Ye tab use hoga jab employee check-in button dabayega, taaki duplicate entry na ho
    Optional<Attendance> findByUserAndAttendanceDate(User user, LocalDate date);

    // 5. Employee ki ID aur Date ke basis pe check karna (Alternative)
    Optional<Attendance> findByUserIdAndAttendanceDate(Long userId, LocalDate date);

    // 6. Date range ke beech ka data lana (Monthly Report ke liye)
    // e.g., 1st Jan se 31st Jan tak ka data
    List<Attendance> findByUserIdAndAttendanceDateBetween(Long userId, LocalDate startDate, LocalDate endDate);

    // 7. Status ke basis pe data lana (e.g., Kitne log 'LATE' aaj aaye)
    List<Attendance> findByStatus(String status);

//Extra: Attendance ko date ke hisab se sort karke lana (Recent first)
    List<Attendance> findAllByOrderByAttendanceDateDesc();
    List<Attendance> findByUserOrderByAttendanceDateDesc(User user);




    List<Attendance> findByUserAndAttendanceDateBetween(User user, LocalDate from, LocalDate to);


}
