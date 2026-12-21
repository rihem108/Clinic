package com.rihem.clinic.service;

import com.rihem.clinic.model.Role;
import com.rihem.clinic.model.User;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;
import java.io.Serializable;

@Named
@SessionScoped
public class CurrentUser implements Serializable {

    private Long id;
    private String username;
    private String fullName;
    private Role role;

    public void login(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.fullName = user.getFullName();
        this.role = user.getRole();
    }

    public boolean isLoggedIn() {
        return id != null;
    }

    public boolean hasRole(Role r) {
        return role == r;
    }

    public String getHomePath() {
        if (role == Role.PATIENT)   return "/patient/home";
        if (role == Role.DOCTOR)    return "/doctor/home";
        if (role == Role.RECEPTION) return "/reception/home";
        return "/login";
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public Role getRole() { return role; }
}
