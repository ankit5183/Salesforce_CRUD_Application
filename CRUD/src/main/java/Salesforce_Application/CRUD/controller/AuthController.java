package Salesforce_Application.CRUD.controller;


import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class AuthController {

    @GetMapping("/auth/success")
    public Map<String, Object> loginSuccess(
            @AuthenticationPrincipal OAuth2User user) {

        return Map.of(
                "message", "Salesforce login successful!",
                "name", user.getAttribute("name"),
                "email", user.getAttribute("email")
        );
    }
}

