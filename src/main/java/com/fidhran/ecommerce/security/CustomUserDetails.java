package com.fidhran.ecommerce.security;

import com.fidhran.ecommerce.entity.Role;
import com.fidhran.ecommerce.entity.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;


import java.util.Collection;
import java.util.Collections;
import java.util.Objects;

public class CustomUserDetails implements UserDetails {

    private final User user;

    public CustomUserDetails(User user) {
        this.user = Objects.requireNonNull(user);
    }

    public User getUserEntity() { return user; }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        Role r = user.getRole();
        if (r == null) return Collections.emptyList();
        return Collections.singletonList(new SimpleGrantedAuthority(r.getName()));
    }

    @Override
    public String getPassword() { return user.getPassword(); }

    @Override
    public String getUsername() { return user.getEmail(); }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return true; }
}

