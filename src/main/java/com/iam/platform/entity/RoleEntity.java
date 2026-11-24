package com.iam.platform.entity;

import com.iam.platform.Role;
import jakarta.persistence.*;

@Entity
@Table(name = "roles")
public class RoleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true, length = 100)
    private Role name;

    @Column(length = 500)
    private String description;

    protected RoleEntity() {
    }

    public RoleEntity(Role name, String description) {
        this.name = name;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public Role getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public void setName(Role name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}