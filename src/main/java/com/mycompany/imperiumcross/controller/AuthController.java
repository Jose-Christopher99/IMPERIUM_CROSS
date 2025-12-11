package com.mycompany.imperiumcross.controller;

import com.mycompany.imperiumcross.model.Persona;
import com.mycompany.imperiumcross.model.Roles;
import com.mycompany.imperiumcross.model.Usuarios;
import com.mycompany.imperiumcross.repository.PersonaRepository;
import com.mycompany.imperiumcross.repository.RolRepository;
import com.mycompany.imperiumcross.repository.UsuarioRepository;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

import java.util.List;
import java.util.UUID;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;


@Controller
public class AuthController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PersonaRepository personaRepository;

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private final String UPLOAD_DIR = System.getProperty("user.dir") + "/uploads/perfiles/";

    // LOGIN (página pública)
    @GetMapping("/login")
    public String mostrarLogin(Model model) {
        model.addAttribute("isPublicPage", true);   // 👈 MOSTRAR SECCIONES DEL NAVBAR
        return "login";
    }

    // FORMULARIO DE REGISTRO (página pública)
    @GetMapping("/registro")
    public String mostrarFormularioRegistro(Model model) {

        Usuarios usuario = new Usuarios();
        usuario.setPersona(new Persona());

        model.addAttribute("usuario", usuario);
        model.addAttribute("isPublicPage", true);   // 👈 MOSTRAR SECCIONES DEL NAVBAR

        return "registro";
    }

    // ROCESAR REGISTRO
    @PostMapping("/registro")
    public String registrarUsuario(
            @Valid @ModelAttribute("usuario") Usuarios usuario,
            BindingResult result,
            Model model,
            HttpServletRequest request
    ) {

        model.addAttribute("isPublicPage", true); // 👈 IMPORTANTE, en caso haya errores

        if (result.hasErrors()) return "registro";

        if (usuarioRepository.findByCorreo(usuario.getCorreo()).isPresent()) {
            model.addAttribute("errorCorreo", "Este correo ya está registrado.");
            return "registro";
        }

        if (personaRepository.findByDocumento(usuario.getPersona().getDocumento()).isPresent()) {
            model.addAttribute("errorDni", "Este documento ya está registrado.");
            return "registro";
        }

        if (!usuario.getContrasena().equals(usuario.getConfirmarContrasena())) {
            model.addAttribute("errorPassword", "Las contraseñas no coinciden.");
            return "registro";
        }

        Roles rolCliente = rolRepository.findByNombreRol("CLIENTE");
        if (rolCliente == null) {
            rolCliente = new Roles("CLIENTE");
            rolRepository.save(rolCliente);
        }
        usuario.setRol(rolCliente);

        // Guardar contraseña cifrada
        String rawPassword = usuario.getContrasena();
        usuario.setContrasena(passwordEncoder.encode(rawPassword));

        // Generar avatar automático
        String avatar = generarAvatarIniciales(usuario.getPersona());
        usuario.getPersona().setFotoPerfil(avatar);

        Persona personaGuardada = personaRepository.save(usuario.getPersona());
        usuario.setPersona(personaGuardada);

        usuarioRepository.save(usuario);

        // LOGIN AUTOMÁTICO DESPUÉS DEL REGISTRO
        UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(
                        usuario.getCorreo(),
                        rawPassword,
                        List.of(new SimpleGrantedAuthority("ROLE_" + rolCliente.getNombreRol()))
                );

        SecurityContextHolder.getContext().setAuthentication(authToken);

        HttpSession session = request.getSession(true);
        session.setAttribute("SPRING_SECURITY_CONTEXT", SecurityContextHolder.getContext());

        return "redirect:/panel";
    }

// REDIRECCIÓN POST LOGIN
@GetMapping("/post-login")
public String postLogin(Authentication auth) {
    // Verificar si es ADMIN o REGISTRADOR
    if (auth.getAuthorities().stream().anyMatch(a -> 
            a.getAuthority().equals("ROLE_ADMIN") || 
            a.getAuthority().equals("ROLE_REGISTRADOR"))) {
        return "redirect:/admin/panel";
    }

    if (auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_COACH"))) {
        return "redirect:/panel";
    }

    return "redirect:/panel";
}

    // GENERAR AVATAR
    private String generarAvatarIniciales(Persona persona) {
        try {
            String inicialNombre = persona.getNombre() != null && !persona.getNombre().isBlank()
                    ? persona.getNombre().trim().substring(0, 1).toUpperCase()
                    : "U";

            String inicialApellido = persona.getApellidoP() != null && !persona.getApellidoP().isBlank()
                    ? persona.getApellidoP().trim().substring(0, 1).toUpperCase()
                    : "";

            String iniciales = inicialNombre + inicialApellido;

            int size = 200;
            BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);

            Graphics2D g2 = img.createGraphics();

            Color bg = new Color(
                    (int) (Math.random() * 150),
                    (int) (Math.random() * 150),
                    255
            );
            g2.setColor(bg);
            g2.fillRect(0, 0, size, size);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 75));

            FontMetrics fm = g2.getFontMetrics();
            int x = (size - fm.stringWidth(iniciales)) / 2;
            int y = ((size - fm.getHeight()) / 2) + fm.getAscent();

            g2.drawString(iniciales, x, y);
            g2.dispose();

            String nombreArchivo = "avatar_" + UUID.randomUUID() + ".png";

            File uploadDir = new File(UPLOAD_DIR);
            if (!uploadDir.exists()) uploadDir.mkdirs();

            File output = new File(UPLOAD_DIR + nombreArchivo);
            ImageIO.write(img, "png", output);

            return nombreArchivo;

        } catch (Exception e) {
            throw new RuntimeException("Error generando avatar: " + e.getMessage());
        }
    }
}
