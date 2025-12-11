package com.mycompany.imperiumcross.controller;

import com.mycompany.imperiumcross.model.Persona;
import com.mycompany.imperiumcross.model.Usuarios;
import com.mycompany.imperiumcross.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@Controller
@RequestMapping("/perfil")
public class PerfilController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private final String UPLOAD_DIR = System.getProperty("user.dir") + "/uploads/perfiles/";

    // MOSTRAR PERFIL
    @GetMapping
    public String mostrarPerfil(Authentication auth, Model model) {

        Usuarios usuario = usuarioService.buscarPorCorreo(auth.getName())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Persona persona = usuario.getPersona();

        String foto = persona.getFotoPerfil();
        boolean fotoInvalida = (foto == null || foto.isBlank());

        if (!fotoInvalida) {
            File archivo = new File(UPLOAD_DIR + foto);
            if (!archivo.exists()) {
                fotoInvalida = true;
            }
        }

        if (fotoInvalida) {
            String avatar = generarAvatarIniciales(persona);
            persona.setFotoPerfil(avatar);
            usuarioService.guardar(usuario);
        }

        model.addAttribute("usuario", usuario);
        return "user/perfil";
    }

    // GUARDAR PERFIL (DATOS + FOTO)
    @PostMapping("/guardar")
    public String guardarPerfil(
            Authentication auth,
            @RequestParam(value = "fotoPerfil", required = false) MultipartFile foto,
            @RequestParam("nombre") String nombre,
            @RequestParam("apellidoP") String apellidoP,
            @RequestParam("apellidoM") String apellidoM,
            @RequestParam("telefono") String telefono,
            @RequestParam("correo") String correo
    ) {

        Usuarios usuario = usuarioService.buscarPorCorreo(auth.getName())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Persona persona = usuario.getPersona();

        persona.setNombre(nombre);
        persona.setApellidoP(apellidoP);
        persona.setApellidoM(apellidoM);
        persona.setTelefono(telefono);
        usuario.setCorreo(correo);
        
        try {

            File uploadDir = new File(UPLOAD_DIR);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            if (foto != null && !foto.isEmpty()) {
                
                String anterior = persona.getFotoPerfil();
                if (anterior != null && !anterior.startsWith("avatar_")) {
                    File archivoViejo = new File(UPLOAD_DIR + anterior);
                    if (archivoViejo.exists()) {
                        archivoViejo.delete();
                    }
                }
                
                String original = foto.getOriginalFilename();
                if (original == null || original.isBlank()) {
                    original = "perfil.png";
                }

                original = original.replace(" ", "_");

                String nombreArchivo = UUID.randomUUID() + "_" + original;

                Path ruta = Paths.get(UPLOAD_DIR, nombreArchivo);
                Files.write(ruta, foto.getBytes());

                persona.setFotoPerfil(nombreArchivo);

            } else {

                if (persona.getFotoPerfil() == null || persona.getFotoPerfil().isBlank()) {
                    String avatar = generarAvatarIniciales(persona);
                    persona.setFotoPerfil(avatar);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        usuarioService.guardar(usuario);

        Authentication newAuth = new UsernamePasswordAuthenticationToken(
                usuario.getCorreo(),
                usuario.getContrasena(),
                SecurityContextHolder.getContext().getAuthentication().getAuthorities()
        );

        SecurityContextHolder.getContext().setAuthentication(newAuth);

        return "redirect:/panel";
    }

    // ELIMINAR FOTO Y GENERAR AVATAR
    @DeleteMapping("/eliminar-foto")
    @ResponseBody
    public Map<String, Object> eliminarFoto(Authentication auth) {

        Map<String, Object> response = new HashMap<>();

        Usuarios usuario = usuarioService.buscarPorCorreo(auth.getName())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Persona persona = usuario.getPersona();

        try {
            String actual = persona.getFotoPerfil();

            if (actual != null && !actual.startsWith("avatar_")) {
                File archivo = new File(UPLOAD_DIR + actual);
                if (archivo.exists()) {
                    archivo.delete();
                }
            }

            String avatar = generarAvatarIniciales(persona);
            persona.setFotoPerfil(avatar);
            usuarioService.guardar(usuario);

            response.put("success", true);
            response.put("avatar", avatar);

        } catch (Exception e) {
            response.put("success", false);
        }

        return response;
    }

    // GENERAR AVATAR
    private String generarAvatarIniciales(Persona persona) {

        try {
            String inicial1 = safeInicial(persona.getNombre());
            String inicial2 = safeInicial(persona.getApellidoP());
            String iniciales = inicial1 + inicial2;

            int size = 220;
            BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2 = img.createGraphics();

            Color bg = new Color(
                    (int) (Math.random() * 100),
                    (int) (Math.random() * 100),
                    200
            );
            g2.setColor(bg);
            g2.fillRect(0, 0, size, size);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Arial", Font.BOLD, 80));

            FontMetrics fm = g2.getFontMetrics();
            int x = (size - fm.stringWidth(iniciales)) / 2;
            int y = ((size - fm.getHeight()) / 2) + fm.getAscent();

            g2.drawString(iniciales, x, y);
            g2.dispose();

            String nombreArchivo = "avatar_" + UUID.randomUUID() + ".png";
            File output = new File(UPLOAD_DIR + nombreArchivo);
            ImageIO.write(img, "png", output);

            return nombreArchivo;

        } catch (Exception e) {
            throw new RuntimeException("Error generando avatar");
        }
    }

    private String safeInicial(String texto) {
        return (texto == null || texto.isBlank())
                ? "X"
                : texto.trim().substring(0, 1).toUpperCase();
    }

    // CAMBIAR CONTRASEÑA
    @PostMapping("/cambiar-password")
    @ResponseBody
    public Map<String, Object> cambiarPassword(
            Authentication auth,
            @RequestParam("actual") String actual,
            @RequestParam("nueva") String nueva
    ) {

        Map<String, Object> response = new HashMap<>();

        Usuarios usuario = usuarioService.buscarPorCorreo(auth.getName())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (!passwordEncoder.matches(actual, usuario.getContrasena())) {
            response.put("success", false);
            response.put("error", "La contraseña actual no es correcta.");
            return response;
        }

        usuario.setContrasena(passwordEncoder.encode(nueva));
        usuarioService.guardar(usuario);

        response.put("success", true);
        response.put("message", "Contraseña actualizada correctamente.");
        return response;
    }
}
