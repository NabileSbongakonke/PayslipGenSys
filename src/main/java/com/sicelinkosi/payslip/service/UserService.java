package com.sicelinkosi.payslip.service;

import com.sicelinkosi.payslip.dto.UserForm;
import com.sicelinkosi.payslip.entity.User;
import com.sicelinkosi.payslip.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    public User findUserById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    public User createUser(UserForm form) {
        if (userRepository.existsByUsername(form.getUsername())) {
            throw new IllegalArgumentException("Username is already in use");
        }
        User user = new User();
        apply(user, form, true);
        return userRepository.save(user);
    }

    public User updateUser(Long id, UserForm form) {
        User user = findUserById(id);
        apply(user, form, false);
        return userRepository.save(user);
    }

    public UserForm toForm(User user) {
        UserForm form = new UserForm();
        form.setUsername(user.getUsername());
        form.setFullName(user.getFullName());
        form.setRole(user.getRole());
        form.setBranch(user.getBranch());
        form.setEmployeeId(user.getEmployeeId());
        form.setActive(user.isActive());
        return form;
    }

    private void apply(User user, UserForm form, boolean requirePassword) {
        user.setUsername(form.getUsername());
        if (requirePassword || (form.getPassword() != null && !form.getPassword().isBlank())) {
            user.setPassword(passwordEncoder.encode(form.getPassword()));
        }
        user.setFullName(form.getFullName());
        user.setRole(form.getRole());
        user.setBranch(form.getBranch());
        user.setEmployeeId(form.getEmployeeId());
        user.setActive(form.isActive());
    }
}
