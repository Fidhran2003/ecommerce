package com.fidhran.ecommerce.service.impl;

import com.fidhran.ecommerce.dto.UserLoginDTO;
import com.fidhran.ecommerce.dto.UserRegisterDTO;
import com.fidhran.ecommerce.entity.Role;
import com.fidhran.ecommerce.entity.User;
import com.fidhran.ecommerce.repository.RoleRepository;
import com.fidhran.ecommerce.repository.UserRepository;
import com.fidhran.ecommerce.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository,
                           RoleRepository roleRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User register(UserRegisterDTO dto) {
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Email is already in use: " + dto.getEmail());
        }

        // resolve role (by id if present, else by name)
        Role role = null;
        if (dto.getRoleId() != null) {
            role = roleRepository.findById(dto.getRoleId())
                    .orElseThrow(() -> new IllegalArgumentException("Role not found with id: " + dto.getRoleId()));
        } else if (dto.getRoleName() != null && !dto.getRoleName().isBlank()) {
            role = roleRepository.findByName(dto.getRoleName())
                    .orElseThrow(() -> new IllegalArgumentException("Role not found with name: " + dto.getRoleName()));
        } else {
            throw new IllegalArgumentException("Role must be provided (roleId or roleName)");
        }

        // create user
        User user = new User();
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setRole(role);

        // hash password
        String hashed = passwordEncoder.encode(dto.getPassword());
        user.setPassword(hashed);

        return userRepository.save(user);
    }

    @Override
    public User authenticate(UserLoginDTO dto) {
        // find user (managed entity)
        User user = userRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        // verify password (using passwordEncoder)
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        // Create a safe copy (NOT the same managed entity) to return to callers
        User safeUser = new User();
        safeUser.setId(user.getId());
        safeUser.setFirstName(user.getFirstName());
        safeUser.setLastName(user.getLastName());
        safeUser.setEmail(user.getEmail());
        safeUser.setPhone(user.getPhone());
        safeUser.setRole(user.getRole());
        //safeUser.setCreatedAt(user.getCreatedAt());
        // DO NOT set password on safeUser — keep it null/absent

        return safeUser;
    }


    @Override
    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + id));
    }

    @Override
    public List<User> getAllUsers() {
        List<User> users = userRepository.findAll();
        // hide passwords
        users.forEach(u -> u.setPassword(null));
        return users;
    }
}

