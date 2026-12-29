package com.transaction.boot.controller;

import com.transaction.boot.DTO.LoginRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {
    private final AuthenticationManager authManager;
    private final HttpSessionSecurityContextRepository rep = new HttpSessionSecurityContextRepository();
    public AuthController(AuthenticationManager authManager){
        this.authManager = authManager;
    }

    @PostMapping("/api/auth/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest, HttpServletRequest request, HttpServletResponse response){
        UsernamePasswordAuthenticationToken authenticationToken
            = UsernamePasswordAuthenticationToken.unauthenticated(loginRequest.username(), loginRequest.realPassword());
        try{
            Authentication auth = authManager.authenticate(authenticationToken);
            request.getSession(); request.changeSessionId();

            SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
            securityContext.setAuthentication(auth);

            rep.saveContext(securityContext, request, response);
        }catch(AuthenticationException e){
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.status(200).build();
    }


}
