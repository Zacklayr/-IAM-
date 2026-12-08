package com.iam.platform.dto;

import java.time.OffsetDateTime;
import java.util.Set;

public class UserResponse {

    private Long id;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private String status;
    private Boolean mfaEnabled;
    private OffsetDateTime createdAt;
    private Set<String> roles;

    public UserResponse() {
    }

    public UserResponse(
            Long id,
            String username,
            String email,
            String firstName,
            String lastName,
            String status,
            Boolean mfaEnabled,
            OffsetDateTime createdAt,
            Set<String> roles
    ) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.status = status;
        this.mfaEnabled = mfaEnabled;
        this.createdAt = createdAt;
        this.roles = roles;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getStatus() { return status; }
    public Boolean getMfaEnabled() { return mfaEnabled; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public Set<String> getRoles() { return roles; }
}
