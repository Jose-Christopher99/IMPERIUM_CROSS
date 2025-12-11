package com.mycompany.imperiumcross.controller;

import com.mycompany.imperiumcross.model.Membresia;
import com.mycompany.imperiumcross.model.MembresiaActivada;
import com.mycompany.imperiumcross.model.Persona;
import com.mycompany.imperiumcross.model.Roles;
import com.mycompany.imperiumcross.model.Usuarios;

import com.mycompany.imperiumcross.service.*;
import com.mycompany.imperiumcross.repository.RolRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final MembresiaService membresiaService;
    private final ProductoService productoService;
    private final HorarioMembresiaService horarioMembresiaService;
    private final UsuarioService usuarioService;
    private final PersonaService personaService;
    private final PasswordEncoder passwordEncoder;
    private final MembresiaActivadaService membresiaActivadaService;
    private final RolRepository rolRepository;
    private final DashboardService dashboardService;
    private final CategoriaProductoService categoriaProductoService;

    public AdminController(
            MembresiaService membresiaService,
            ProductoService productoService,
            HorarioMembresiaService horarioMembresiaService,
            UsuarioService usuarioService,
            PersonaService personaService,
            PasswordEncoder passwordEncoder,
            MembresiaActivadaService membresiaActivadaService,
            RolRepository rolRepository,
            DashboardService dashboardService,
            CategoriaProductoService categoriaProductoService
    ) {
        this.membresiaService = membresiaService;
        this.productoService = productoService;
        this.horarioMembresiaService = horarioMembresiaService;
        this.usuarioService = usuarioService;
        this.personaService = personaService;
        this.passwordEncoder = passwordEncoder;
        this.membresiaActivadaService = membresiaActivadaService;
        this.rolRepository = rolRepository;
        this.dashboardService = dashboardService;
        this.categoriaProductoService = categoriaProductoService;
    }

    @GetMapping("/panel")
    public String panel(Model model) {
        model.addAttribute("totalMembresias", membresiaService.listarTodos().size());
        model.addAttribute("totalProductos", productoService.listarTodos().size());
        model.addAttribute("totalHorarios", horarioMembresiaService.listarTodos().size());
        model.addAttribute("contenido", "admin/fragments/dashboard :: contenidoDashboard");
        return "admin/panel";
    }

    // LISTA USUARIOS
    @GetMapping("/usuarios")
    public String usuarios(Model model) {
        model.addAttribute("usuarios", usuarioService.listarTodos());
        return "admin/usuarios";
    }

    // OBTENER DATOS PARA MODAL
    @GetMapping("/usuarios/datos/{id}")
    @ResponseBody
    public Map<String, Object> obtenerDatosUsuario(@PathVariable Integer id) {

        Optional<Usuarios> opUs = usuarioService.buscarPorId(id);
        if (opUs.isEmpty()) {
            return Map.of("status", "NOT_FOUND");
        }

        Usuarios u = opUs.get();
        Persona p = u.getPersona();

        if (p == null) {
            return Map.of("status", "ERROR", "msg", "Este usuario no tiene persona asociada.");
        }

        MembresiaActivada activa = membresiaActivadaService.obtenerActivaPorCliente(p);

        Map<String, Object> data = new HashMap<>();
        data.put("status", "OK");

        data.put("idPersona", p.getIdPersona());
        data.put("documento", p.getDocumento());
        data.put("tipoDoc", p.getTipoDoc());
        data.put("nombre", p.getNombre());
        data.put("apellidoP", p.getApellidoP());
        data.put("apellidoM", p.getApellidoM());
        data.put("telefono", p.getTelefono());
        data.put("fotoPerfil", p.getFotoPerfil());

        data.put("idUsuario", u.getIdUsuario());
        data.put("correo", u.getCorreo());
        data.put("rol", u.getRol() != null ? u.getRol().getNombreRol() : "Sin Rol");
        data.put("estadoUsuario", u.getEstado());
        data.put("fechaRegistro", u.getFechaRegistro().toString());

        if (activa != null) {
            data.put("membresiaActiva", true);
            data.put("nombreMembresia", activa.getMembresia().getNombre());
            data.put("inicio", activa.getFechaInicio().toString());
            data.put("fin", activa.getFechaFin().toString());
            data.put("diasRestantes", membresiaActivadaService.diasRestantes(activa));
            data.put("diasCongelados", activa.getDiasCongelados());
            data.put("fechaPausa", activa.getFechaPausa());
        } else {
            data.put("membresiaActiva", false);
        }

        return data;
    }

    // ACTUALIZAR USUARIO
    @PostMapping("/usuarios/actualizar")
    @ResponseBody
    public String actualizarUsuario(@RequestBody Map<String, String> datos) {
        try {

            Integer idUsuario = Integer.valueOf(datos.get("idUsuario"));
            Integer idPersona = Integer.valueOf(datos.get("idPersona"));

            Optional<Usuarios> opU = usuarioService.buscarPorId(idUsuario);
            Optional<Persona> opP = personaService.buscarPorId(idPersona);

            if (opU.isEmpty() || opP.isEmpty()) {
                return "ERROR";
            }

            Usuarios usu = opU.get();
            Persona per = opP.get();

            per.setDocumento(datos.get("documento"));
            per.setTipoDoc(datos.get("tipoDoc"));
            per.setNombre(datos.get("nombre"));
            per.setApellidoP(datos.get("apellidoP"));
            per.setApellidoM(datos.get("apellidoM"));
            per.setTelefono(datos.get("telefono"));
            personaService.guardar(per);

            Roles rol = rolRepository.findByNombreRol(datos.get("rol"));
            if (rol == null) {
                return "ERROR";
            }
            usu.setRol(rol);

            usu.setCorreo(datos.get("correo"));
            usu.setEstado(Boolean.valueOf(datos.get("estadoUsuario")));

            if (!datos.get("nuevaContrasena").trim().isEmpty()) {
                usu.setContrasena(passwordEncoder.encode(datos.get("nuevaContrasena")));
            }

            usuarioService.guardar(usu);
            return "OK";

        } catch (Exception e) {
            e.printStackTrace();
            return "ERROR";
        }
    }

    // ELIMINAR USUARIO
    @PostMapping("/usuarios/eliminar/{id}")
    @ResponseBody
    public String eliminarUsuario(@PathVariable Integer id) {

        Optional<Usuarios> opU = usuarioService.buscarPorId(id);
        if (opU.isEmpty()) {
            return "NOT_FOUND";
        }

        Usuarios u = opU.get();
        Persona p = u.getPersona();

        if (p == null) {
            usuarioService.eliminar(u.getIdUsuario());
            return "OK";
        }

        if (membresiaActivadaService.obtenerActivaPorCliente(p) != null) {
            return "MEMBRESIA_ACTIVA";
        }

        membresiaActivadaService.listarPorCliente(p)
                .forEach(m -> membresiaActivadaService.eliminar(m.getIdActivacion()));

        u.setPersona(null);
        usuarioService.guardar(u);

        usuarioService.eliminar(u.getIdUsuario());
        personaService.eliminar(p.getIdPersona());

        return "OK";
    }

    // ACTIVAR / DESACTIVAR usuario
    @PostMapping("/usuarios/toggle/{id}")
    @ResponseBody
    public String toggleUsuario(@PathVariable Integer id) {

        Optional<Usuarios> opt = usuarioService.buscarPorId(id);
        if (opt.isEmpty()) {
            return "NOT_FOUND";
        }

        Usuarios u = opt.get();

        boolean tieneMembresia = membresiaActivadaService.clienteTieneMembresiaActiva(u.getPersona());

        if (tieneMembresia && u.getEstado()) {
            return "MEMBRESIA_ACTIVA";
        }

        u.setEstado(!u.getEstado());
        usuarioService.guardar(u);

        return u.getEstado() ? "REACTIVADO" : "DESACTIVADO";
    }

    // PAUSAR MEMBRESÍA
    @PostMapping("/usuarios/membresia/pausar/{id}")
    @ResponseBody
    public String pausarMembresia(@PathVariable Integer id) {

        Optional<Usuarios> opU = usuarioService.buscarPorId(id);
        if (opU.isEmpty()) {
            return "NOT_FOUND";
        }

        Persona cliente = opU.get().getPersona();
        MembresiaActivada activa = membresiaActivadaService.obtenerActivaPorCliente(cliente);

        if (activa == null) {
            return "NO_MEMBRESIA";
        }
        if (activa.getFechaPausa() != null) {
            return "YA_PAUSADA";
        }

        activa.setFechaPausa(LocalDate.now());
        activa.setEstado(false);

        membresiaActivadaService.guardar(activa);

        return "OK";
    }

    // REACTIVAR MEMBRESÍA
    @PostMapping("/usuarios/membresia/reactivar/{id}")
    @ResponseBody
    public String reactivarMembresia(@PathVariable Integer id) {

        Optional<Usuarios> opU = usuarioService.buscarPorId(id);
        if (opU.isEmpty()) {
            return "NOT_FOUND";
        }

        Persona cliente = opU.get().getPersona();
        MembresiaActivada activa = membresiaActivadaService.obtenerActivaPorCliente(cliente);

        if (activa == null) {
            return "NO_MEMBRESIA";
        }
        if (activa.getFechaPausa() == null) {
            return "NO_PAUSADA";
        }

        int diasCongelados = (int) ChronoUnit.DAYS.between(
                activa.getFechaPausa(),
                LocalDate.now()
        );

        activa.setDiasCongelados((activa.getDiasCongelados() == null ? 0 : activa.getDiasCongelados()) + diasCongelados);
        activa.setFechaFin(activa.getFechaFin().plusDays(diasCongelados));

        activa.setFechaPausa(null);
        activa.setEstado(true);

        membresiaActivadaService.guardar(activa);

        return "OK";
    }

// DASHBOARD (Vista principal del panel)
@GetMapping("/dashboard")
    public String mostrarDashboard(Model model) {
        model.addAttribute("categorias", categoriaProductoService.listarTodos());
        return "admin/dashboard";
    }

    @GetMapping("/api/dashboard")
    @ResponseBody
    public Map<String, Object> apiDashboard(
            @RequestParam(required = false) Integer mes,
            @RequestParam(required = false) Integer anio,
            @RequestParam(required = false) String categoria
    ) {
        return dashboardService.obtenerDashboardFiltrado(mes, anio, categoria);
    }

    // CORRECCIÓN AQUÍ:
    // Quitamos "/admin" porque la clase ya lo tiene arriba.
    // Queda: /admin + /planes = /admin/planes
    @GetMapping("/planes") 
    public String verPlanes(Model model) {
        // Agregamos la lista para que se vea en la tabla
        model.addAttribute("membresias", membresiaService.listarTodos());
        return "admin/planes";
    }
    
    // --- GESTIÓN DE PLANES (MEMBRESÍAS) ---

    // 1. Mostrar formulario para CREAR NUEVO plan
    @GetMapping("/planes/nuevo")
    public String nuevoPlan(Model model) {
        model.addAttribute("membresia", new Membresia());
        return "admin/formPlanes"; 
    }

    // 2. Mostrar formulario para EDITAR plan existente
    @GetMapping("/planes/editar/{id}")
    public String editarPlan(@PathVariable Integer id, Model model) {
        Optional<Membresia> optionalMembresia = membresiaService.buscarPorId(id);
        
        if (optionalMembresia.isPresent()) {
            model.addAttribute("membresia", optionalMembresia.get());
            return "admin/formPlanes"; 
        } else {
            return "redirect:/admin/planes";
        }
    }

    // 3. GUARDAR el plan (Sirve para Crear y Actualizar)
    @PostMapping("/planes/guardar")
    public String guardarPlan(@ModelAttribute Membresia membresia) {
        // Aseguramos que si es nuevo, el estado por defecto sea true si viene nulo
        if(membresia.getEstado() == null) {
            membresia.setEstado(true);
        }
        
        membresiaService.guardar(membresia);
        return "redirect:/admin/planes";
    }

    // 4. ELIMINAR plan
    @GetMapping("/planes/eliminar/{id}") 
    public String eliminarPlan(@PathVariable Integer id) {
        membresiaService.eliminar(id);
        return "redirect:/admin/planes";
    }
    
    
    // --- GESTIÓN DE HORARIOS ---

    // 1. Listar Horarios
    @GetMapping("/horarios")
    public String verHorarios(Model model) {
        // Asumo que tu servicio se llama 'horarioMembresiaService'
        model.addAttribute("horarios", horarioMembresiaService.listarTodos());
        return "admin/horarios";
    }

    // 2. Formulario Nuevo
    @GetMapping("/horarios/nuevo")
    public String nuevoHorario(Model model) {
        // Asumo que tu clase se llama 'HorarioMembresia'
        model.addAttribute("horario", new com.mycompany.imperiumcross.model.HorarioMembresia());
        return "admin/formHorario";
    }

    // 3. Formulario Editar
    @GetMapping("/horarios/editar/{id}")
    public String editarHorario(@PathVariable Integer id, Model model) {
        Optional<com.mycompany.imperiumcross.model.HorarioMembresia> op = horarioMembresiaService.buscarPorId(id);
        if (op.isPresent()) {
            model.addAttribute("horario", op.get());
            return "admin/formHorario";
        }
        return "redirect:/admin/horarios";
    }

    // 4. Guardar
    @PostMapping("/horarios/guardar")
    public String guardarHorario(@ModelAttribute com.mycompany.imperiumcross.model.HorarioMembresia horario) {
        if(horario.getEstado() == null) {
            horario.setEstado(true);
        }
        horarioMembresiaService.guardar(horario);
        return "redirect:/admin/horarios";
    }

    // 5. Eliminar
    @GetMapping("/horarios/eliminar/{id}")
    public String eliminarHorario(@PathVariable Integer id) {
        horarioMembresiaService.eliminar(id);
        return "redirect:/admin/horarios";
    }
    
}
