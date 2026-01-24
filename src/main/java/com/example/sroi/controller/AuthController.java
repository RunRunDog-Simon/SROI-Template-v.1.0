package com.example.sroi.controller;

import com.example.sroi.domain.UserAccount;
import com.example.sroi.domain.enums.Role;
import com.example.sroi.dto.auth.LoginRequest;
import com.example.sroi.dto.auth.LoginResponse;
import com.example.sroi.dto.auth.RegisterRequest;
import com.example.sroi.exception.BadRequestException;
import com.example.sroi.repo.UserAccountRepository;
import com.example.sroi.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authManager;
    private final JwtService jwtService;
    private final UserAccountRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    public AuthController(AuthenticationManager authManager,
                          JwtService jwtService,
                          UserAccountRepository userRepository,
                          PasswordEncoder passwordEncoder) {
        this.authManager = authManager;
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest req) {
        Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.username, req.password)
        );

        // role 取第一個 authority：ROLE_OWNER / ROLE_ASSISTANT
        String authority = auth.getAuthorities().stream().findFirst()
                .map(a -> a.getAuthority()).orElse("ROLE_ASSISTANT");
        String role = authority.replace("ROLE_", "");

        String token = jwtService.generateToken(req.username, role);
        return new LoginResponse(token, req.username, role);
    }

    @PostMapping("/register")
    public String register(@Valid @RequestBody RegisterRequest req) {
        // 檢查如果是助理，project_id 不能是空的或 0
        if (req.role == Role.ASSISTANT && (req.projectId == null || req.projectId == 0)) {
            throw new BadRequestException("助理必須綁定一個有效的計畫 ID");
        }

        UserAccount newUser = new UserAccount(
                req.username,
                passwordEncoder.encode(req.password),
                req.role,
                req.role == Role.OWNER ? null : req.projectId // OWNER 強制為 null
        );
        userRepository.save(newUser);
        return "註冊成功";
    }
}
