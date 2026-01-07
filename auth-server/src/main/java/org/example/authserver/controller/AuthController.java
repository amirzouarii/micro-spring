package org.example.authserver.controller;




import lombok.AllArgsConstructor;
import org.example.authserver.DTO.AuthenticationRequest;
import org.example.authserver.service.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@AllArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    @PostMapping("/login")
    public String login(@RequestBody AuthenticationRequest request) {
        // 1. Valide les identifiants via le manager de Spring Security
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        // 2. Si l'authentification réussit, on charge les détails de l'utilisateur
        final UserDetails user = userDetailsService.loadUserByUsername(request.getUsername());

        // 3. On génère et retourne le token JWT
        return jwtService.generateToken(user);
    }
}