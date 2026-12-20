package Salesforce_Application.CRUD.controller;

import org.springframework.security.core.Authentication;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.servlet.view.RedirectView;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class AuthController {

    @GetMapping("/api/auth/status")
public ResponseEntity<?> checkLogin(
        Authentication authentication) {

    if (authentication == null ||
        !authentication.isAuthenticated()) {

        return ResponseEntity.status(401).build();
    }

    return ResponseEntity.ok().build();
}

    @GetMapping("/auth/success")
   public RedirectView loginSuccess(
        @AuthenticationPrincipal OAuth2User user) {

         return new RedirectView(
        "https://salesforce-crud-application-site.onrender.com/"
    );
    }
    
    @GetMapping("/csrf")
    public CsrfToken csrf(CsrfToken csrfToken) {
        return csrfToken;
    }
}

