package com.sicelinkosi.payslip.controller;

import com.sicelinkosi.payslip.dto.UserForm;
import com.sicelinkosi.payslip.enums.UserRole;
import com.sicelinkosi.payslip.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserController {
    private final UserService userService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("users", userService.findAllUsers());
        return "users/list";
    }

    @GetMapping("/new")
    public String newUser(Model model) {
        model.addAttribute("form", new UserForm());
        model.addAttribute("roles", UserRole.values());
        return "users/form";
    }

    @PostMapping
    public String create(@ModelAttribute("form") UserForm form) {
        userService.createUser(form);
        return "redirect:/users";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("form", userService.toForm(userService.findUserById(id)));
        model.addAttribute("userId", id);
        model.addAttribute("roles", UserRole.values());
        return "users/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @ModelAttribute("form") UserForm form) {
        userService.updateUser(id, form);
        return "redirect:/users";
    }
}
