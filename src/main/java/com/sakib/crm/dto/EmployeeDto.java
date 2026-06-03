package com.sakib.crm.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
//  Note: Ye DTO EmployeeDropDown ke liye hai, jab ham koi naya lead add karte hai
//  To ek employee ko assign krte hai ye uske liye hai..
//  Add lead me iska use ho rha hai...
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class EmployeeDto {

    private Long id;
    private String name;
    private String email;
}
