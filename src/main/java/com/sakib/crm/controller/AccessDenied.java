package com.sakib.crm.controller;

import org.springframework.boot.webmvc.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
@Controller
public class AccessDenied implements ErrorController {


//    this is for handling access denied page when user tries to access a page without proper authorization
    @GetMapping("/access-denied")
    public String accessDenied() {
        return "access-denied";
    }

//    this is for handling 404 error page when user tries to access a page that does not exist
    @GetMapping("/error")
    public String handleError() {
        return "error/custom-error";
    }


}
