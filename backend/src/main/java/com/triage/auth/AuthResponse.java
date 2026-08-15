package com.triage.auth;

import com.triage.common.Role;

public class AuthResponse {

    private String token;
    private Long userId;
    private String email;
    private String name;
    private Role role;
    private Long developerId;

    public AuthResponse() {}

    public AuthResponse(String token, Long userId, String email, String name, Role role, Long developerId) {
        this.token = token;
        this.userId = userId;
        this.email = email;
        this.name = name;
        this.role = role;
        this.developerId = developerId;
    }

    public static AuthResponseBuilder builder() {
        return new AuthResponseBuilder();
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public Long getDeveloperId() { return developerId; }
    public void setDeveloperId(Long developerId) { this.developerId = developerId; }

    public static class AuthResponseBuilder {
        private String token;
        private Long userId;
        private String email;
        private String name;
        private Role role;
        private Long developerId;

        AuthResponseBuilder() {}

        public AuthResponseBuilder token(String token) { this.token = token; return this; }
        public AuthResponseBuilder userId(Long userId) { this.userId = userId; return this; }
        public AuthResponseBuilder email(String email) { this.email = email; return this; }
        public AuthResponseBuilder name(String name) { this.name = name; return this; }
        public AuthResponseBuilder role(Role role) { this.role = role; return this; }
        public AuthResponseBuilder developerId(Long developerId) { this.developerId = developerId; return this; }

        public AuthResponse build() {
            return new AuthResponse(token, userId, email, name, role, developerId);
        }
    }
}
