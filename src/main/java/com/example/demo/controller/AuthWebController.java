package com.example.demo.controller;

import com.example.demo.model.User;
import com.example.demo.security.AuthRequest;
import com.example.demo.security.JwtService;
import com.example.demo.service.UserService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class AuthWebController {

    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtService jwtService;
    private final UserService userService;

    @GetMapping("/web/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/web/register")
    public String registerUser(@ModelAttribute User user, RedirectAttributes redirectAttributes) {
        try {
            userService.save(user);
            redirectAttributes.addFlashAttribute("registered", "Cuenta creada exitosamente. Ahora puedes iniciar sesión.");
            return "redirect:/web/login";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al crear la cuenta. Inténtalo de nuevo.");
            return "redirect:/web/register";
        }
    }

    @GetMapping("/web/login")
    public String showLoginForm(Model model) {
        model.addAttribute("authRequest", new AuthRequest());
        return "login";
    }

    @PostMapping("/web/login")
    public String login(@ModelAttribute AuthRequest request, HttpServletResponse response, RedirectAttributes redirectAttributes) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getTaxId(), request.getPassword())
            );

            final UserDetails userDetails = userDetailsService.loadUserByUsername(request.getTaxId());
            final String token = jwtService.generateToken(userDetails);

            // Crear cookie con el JWT
            Cookie cookie = new Cookie("jwt", token);
            cookie.setHttpOnly(true);
            cookie.setPath("/");
            cookie.setMaxAge(60 * 60 * 24); // 24 horas
            response.addCookie(cookie);

            return "redirect:/web/users";

        } catch (AuthenticationException e) {
            redirectAttributes.addFlashAttribute("error", "Credenciales inválidas. Inténtalo de nuevo.");
            return "redirect:/web/login";
        }
    }

    @GetMapping("/web/logout")
    public String logout(HttpServletResponse response) {
        // Eliminar cookie
        Cookie cookie = new Cookie("jwt", null);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);

        return "redirect:/web/login?logout";
    }
}
