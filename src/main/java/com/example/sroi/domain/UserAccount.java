package com.example.sroi.domain;

import com.example.sroi.domain.enums.Role;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "user_accounts")
public class UserAccount {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String username;

    @Column(nullable = false, length = 120)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    // Assistant 綁定 project；Owner 可為 null
    @Column(name = "project_id")
    private Long projectId;


    public UserAccount(String username, String passwordHash, Role role, Long projectId) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.projectId = projectId;
    }

    public Long getId() {return id;}
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public Role getRole() { return role; }
    public Long getProjectId() { return projectId; }
}