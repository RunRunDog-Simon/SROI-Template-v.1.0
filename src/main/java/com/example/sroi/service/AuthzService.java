package com.example.sroi.service;


import com.example.sroi.domain.UserAccount;
import com.example.sroi.domain.enums.Role;
import com.example.sroi.exception.ForbiddenException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AuthzService {

    public String username(Authentication auth){
        return auth.getName();
    }

    public Role role(UserAccount user){
        return user.getRole();
    }

    public void requireOwner(UserAccount user) {
        if (user.getRole() != Role.OWNER) {
            throw new ForbiddenException("OWNER role required.");
        }
    }

    public void requireAssistant(UserAccount user) {
        if (user.getRole() != Role.ASSISTANT) {
            throw new ForbiddenException("ASSISTANT role required.");
        }
    }

    public void requireProjectAccess(UserAccount user, Long projectId) {
        if (user.getRole() == Role.OWNER) return;
        // Assistant must match bound project
        if (user.getProjectId() == null || !user.getProjectId().equals(projectId)) {
            throw new ForbiddenException("No access to this project.");
        }
    }
}
