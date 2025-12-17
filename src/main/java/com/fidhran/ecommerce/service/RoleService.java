package com.fidhran.ecommerce.service;

import com.fidhran.ecommerce.entity.Role;

import java.util.List;

public interface RoleService {
    Role createRole(Role role);
    Role getRoleById(Long id);
    List<Role> getAllRoles();
    void deleteRole(Long id);
}

