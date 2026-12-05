package com.ems.employee_manager_api.controller;

import com.ems.employee_manager_api.config.CurrentUserProvider;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;

@RestController
@RequestMapping("/api")
public class WhoAmIController {


    private final CurrentUserProvider currentUser;

    private record WhoAmIResponse(String sub, String username, Set<String> roles){};
    @Autowired
    public WhoAmIController(CurrentUserProvider currentUser) {
        this.currentUser = currentUser;
    }

    @GetMapping("/whoami")
    @Operation(summary = "Returns the identity extracted from JWT")
    public WhoAmIResponse whoAmI(){
        return new WhoAmIResponse(currentUser.getSub(), currentUser.getUsername(), currentUser.getRoles());

    }
}
