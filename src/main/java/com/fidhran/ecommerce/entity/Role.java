package com.fidhran.ecommerce.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "roles")
public class Role implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // e.g. "ROLE_ADMIN", "ROLE_USER"
    @Column(name = "name", nullable = false, unique = true, length = 50)
    private String name;

    // No-arg constructor required by JPA
    public Role() {
    }

    // Convenience constructor
    public Role(String name) {
        this.name = name;
    }

    // Full-arg constructor
    public Role(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    // Getters and setters (explicit, no Lombok)
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    // equals & hashCode based on 'id' (good for entities)
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Role)) return false;
        Role role = (Role) o;
        return Objects.equals(getId(), role.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }

    // Helpful toString
    @Override
    public String toString() {
        return "Role{" +
                "id=" + id +
                ", name='" + name + '\'' +
                '}';
    }
}
