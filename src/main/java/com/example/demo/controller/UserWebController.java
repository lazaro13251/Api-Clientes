package com.example.demo.controller;

import com.example.demo.model.User;
import com.example.demo.service.UserService;
import java.util.Collections;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
@RequestMapping("/web/users")
@RequiredArgsConstructor
public class UserWebController {

    private final UserService userService;

    @GetMapping
    public String listUsers(Model model) {
        ResponseEntity<Object> response = userService.findAll(null, null);
        Object responseBody = response.getBody();

        if (responseBody == null) {
            model.addAttribute("users", Collections.emptyList());
        } else {
            model.addAttribute("users", responseBody);
        }

        return "users"; // Devuelve el nombre de la plantilla: "users.html"
    }

    @GetMapping("/new")
    public String showAddUserForm(Model model) {
        model.addAttribute("user", new User());
        return "add-user"; // Devuelve el nombre de la plantilla: "add-user.html"
    }

    @PostMapping
    public String addUser(@ModelAttribute User user) {
        userService.save(user);
        return "redirect:/web/users"; // Redirige a la lista de usuarios después de guardar
    }

    @GetMapping("/edit/{id}")
    public String showEditUserForm(@PathVariable String id, Model model) {
        User user = userService.findById(id);
        model.addAttribute("user", user);
        return "edit-user";
    }

    @PostMapping("/update/{id}")
    public String updateUser(@PathVariable String id, @ModelAttribute User user) {
        userService.update(id, user);
        return "redirect:/web/users";
    }

    @GetMapping("/delete/{id}")
    public String deleteUser(@PathVariable String id) {
        userService.deleteById(id);
        return "redirect:/web/users";
    }
}
