package com.mycompany.imperiumcross.controller;

import com.mycompany.imperiumcross.model.ClaseProgramada;
import com.mycompany.imperiumcross.model.Usuarios;
import com.mycompany.imperiumcross.service.ClaseProgramadaService;
import com.mycompany.imperiumcross.service.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin/clases")
public class ClaseProgramadaAdminController {

    @Autowired
    private ClaseProgramadaService claseService;

    @Autowired
    private UsuarioService usuarioService;

   private List<String[]> obtenerBloquesHorarios() {
    return List.of(
            // Lunes a Viernes
            new String[]{"06:00", "07:00", "LV"},
            new String[]{"07:00", "08:00", "LV"},
            new String[]{"08:00", "09:00", "LV"},
            new String[]{"09:00", "10:00", "LV"},
            new String[]{"10:00", "11:00", "LV"},
            new String[]{"16:00", "17:00", "LV"},
            new String[]{"17:00", "18:00", "LV"},
            new String[]{"18:00", "19:00", "LV"},
            new String[]{"19:00", "20:00", "LV"},
            new String[]{"20:00", "21:00", "LV"},

            // Sábado
            new String[]{"09:00", "11:00", "SAB"},
            new String[]{"11:00", "12:00", "SAB"},
            new String[]{"12:00", "14:00", "SAB"},

            // Domingo
            new String[]{"09:00", "11:00", "DOM"}
    );
}

    @GetMapping
    public String listarClases(Model model, HttpServletRequest request) {

        model.addAttribute("clases", claseService.listarTodas());

        List<Usuarios> coaches = usuarioService.listarPorRol("COACH");
        Map<Long, String> coachesMap = new HashMap<>();
        for (Usuarios c : coaches) {
            coachesMap.put(
                    c.getIdUsuario().longValue(),
                    c.getPersona().getNombre() + " " + c.getPersona().getApellidoP()
            );
        }
        model.addAttribute("coachesMap", coachesMap);

        if ("XMLHttpRequest".equals(request.getHeader("X-Requested-With"))) {
            return "admin/clases :: contenido";
        }

        return "admin/clases";
    }

    @GetMapping("/view")
    public String vistaClasesAjax(Model model) {
        model.addAttribute("clases", claseService.listarTodas());

        List<Usuarios> coaches = usuarioService.listarPorRol("COACH");
        Map<Long, String> coachesMap = new HashMap<>();
        for (Usuarios c : coaches) {
            coachesMap.put(
                    c.getIdUsuario().longValue(),
                    c.getPersona().getNombre() + " " + c.getPersona().getApellidoP()
            );
        }

        model.addAttribute("coachesMap", coachesMap);

        return "admin/clases :: contenido";
    }

    @GetMapping("/nueva/view")
    public String nuevaClaseForm(Model model) {
        model.addAttribute("clase", new ClaseProgramada());
        model.addAttribute("bloques", obtenerBloquesHorarios());
        model.addAttribute("tipos", ClaseProgramada.TipoClase.values());
        model.addAttribute("coaches", usuarioService.listarPorRol("COACH"));

        return "admin/formClase :: contenidoFormClase";
    }

    @GetMapping("/editar/{id}/view")
    public String editarClase(@PathVariable Long id, Model model) {

        ClaseProgramada clase = claseService.buscarPorId(id);
        if (clase == null) {
            return "admin/clases :: contenido";
        }

        model.addAttribute("clase", clase);
        model.addAttribute("bloques", obtenerBloquesHorarios());
        model.addAttribute("tipos", ClaseProgramada.TipoClase.values());
        model.addAttribute("coaches", usuarioService.listarPorRol("COACH"));

        return "admin/formClase :: contenidoFormClase";
    }

    @PostMapping("/guardar")
    public String guardarClase(@ModelAttribute ClaseProgramada clase, Model model) {

        if (clase.getEstado() == null) {
            clase.setEstado(true);
        }

        for (String[] bloque : obtenerBloquesHorarios()) {
            if (bloque[0].equals(clase.getHoraInicio().toString())) {
                clase.setHoraFin(LocalTime.parse(bloque[1]));
                break;
            }
        }

        claseService.guardar(clase);

        model.addAttribute("clases", claseService.listarTodas());

        List<Usuarios> coaches = usuarioService.listarPorRol("COACH");
        Map<Long, String> coachesMap = new HashMap<>();
        for (Usuarios c : coaches) {
            coachesMap.put(
                    c.getIdUsuario().longValue(),
                    c.getPersona().getNombre() + " " + c.getPersona().getApellidoP()
            );
        }
        model.addAttribute("coachesMap", coachesMap);

        return "admin/clases :: contenido";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarClase(@PathVariable Long id, Model model) {

        claseService.eliminar(id);

        model.addAttribute("clases", claseService.listarTodas());

        List<Usuarios> coaches = usuarioService.listarPorRol("COACH");
        Map<Long, String> coachesMap = new HashMap<>();
        for (Usuarios c : coaches) {
            coachesMap.put(
                    c.getIdUsuario().longValue(),
                    c.getPersona().getNombre() + " " + c.getPersona().getApellidoP()
            );
        }
        model.addAttribute("coachesMap", coachesMap);

        return "admin/clases :: contenido";
    }

}
