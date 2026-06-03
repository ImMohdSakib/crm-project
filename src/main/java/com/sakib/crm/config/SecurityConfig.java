package com.sakib.crm.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth

                        // Public
                        .requestMatchers("/", "/about", "/services", "/contact", "/modules").permitAll()
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/favicon.png").permitAll()

                        // Admin only
                        .requestMatchers(
                                "/register",
                                "/admin/**",
//                                "/client/add",
//                                "/client/save",
                                "/client/edit/**",
                                "/client/update",
                                "/client/delete/**",

                                "/leads/add",
                                "/leads/save",
                                "/leads/edit/**",
                                "/leads/update",
                                "/leads/delete/**",

                                "/project/add",
                                "/project/save",
                                "/project/edit/**",
                                "/project/update",
                                "/project/update-status",
                                "/project/delete/**",

                                "/assignment/add",
                                "/assignment/save",
//                                "/assignment/edit/**",
//                                "/assignment/update",
                                "/assignment/delete/**",
                                "/assignment/add-notes/**",
                                "/assignment/all-employee-notes/**",

                                "/complaint/all",

                                "/employee/add-employee",
                                "/employee/edit/**",
                                "/employee/delete/**"
                        ).hasRole("ADMIN")

                        // Employee only
//                        .requestMatchers("/employee/**")
//                        .hasRole("EMPLOYEE")

                        // (Admin + Employee)
                        .requestMatchers(
                                "/client/**",
                                "/leads/**",
                                "/project/**",
                                "/assignment/**",
                                "/admin/view/**",
                                "/employee/profile",
                                "/employee/edit-profile",
                                "/employee/**")
                                .hasAnyRole("ADMIN", "EMPLOYEE")

                                .anyRequest().authenticated()
                )
                .exceptionHandling(ex -> ex
                        .accessDeniedPage("/access-denied")
                )
                .formLogin(login -> login
                        .loginPage("/login")
                        .defaultSuccessUrl("/dashboard", true)
                        .permitAll()
                )
                .logout(logout -> logout.permitAll());

        return http.build();
    }
}
