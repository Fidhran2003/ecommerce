package com.fidhran.ecommerce.service;

import com.fidhran.ecommerce.dto.UserLoginDTO;
import com.fidhran.ecommerce.dto.UserRegisterDTO;
import com.fidhran.ecommerce.entity.User;

import java.util.List;

public interface UserService {
    User register(UserRegisterDTO dto);
    User authenticate(UserLoginDTO dto);
    User getById(Long id);
    List<User> getAllUsers();
}

