package com.mycompany.imperiumcross.controller;

import com.mycompany.imperiumcross.dto.ItemVentaDTO;
import com.mycompany.imperiumcross.dto.VentaMembresiaDTO;
import com.mycompany.imperiumcross.dto.VentaProductoDTO;
import com.mycompany.imperiumcross.model.Usuarios;
import com.mycompany.imperiumcross.repository.UsuarioRepository;
import com.mycompany.imperiumcross.service.HorarioMembresiaService; // <--- IMPORTANTE
import com.mycompany.imperiumcross.service.MembresiaService;
import com.mycompany.imperiumcross.service.ProductoService;
import com.mycompany.imperiumcross.service.VentaMembresiaService;
import com.mycompany.imperiumcross.service.VentaService;
import java.util.Optional;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.support.SessionStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/registrador")
@SessionAttributes("carrito")
public class RegistradorController {

    private final VentaService ventaService;
    private final ProductoService productoService;
    private final VentaMembresiaService ventaMembresiaService;
    private final MembresiaService membresiaService;
    private final UsuarioRepository usuariosRepository;
    
    // 1. Declaramos el servicio de horarios
    private final HorarioMembresiaService horarioMembresiaService; 

    public RegistradorController(
            UsuarioRepository usuariosRepository, 
            VentaService ventaService, 
            ProductoService productoService, 
            VentaMembresiaService ventaMembresiaService, 
            MembresiaService membresiaService,
            HorarioMembresiaService horarioMembresiaService // 2. Lo inyectamos en el constructor
    ) {
        this.ventaService = ventaService;
        this.productoService = productoService;
        this.ventaMembresiaService = ventaMembresiaService;
        this.membresiaService = membresiaService;
        this.usuariosRepository = usuariosRepository;
        this.horarioMembresiaService = horarioMembresiaService; // 3. Lo inicializamos
    }
    
    @ModelAttribute("carrito")
    public VentaProductoDTO setUpCarrito(){
        return new VentaProductoDTO();
    }
    
    @GetMapping("/nuevo")
    public String mostrarFormularioVenta(@ModelAttribute("carrito") VentaProductoDTO carrito, Model model){
        model.addAttribute("productosDisponibles", productoService.listarTodos());
        model.addAttribute("metodosPago", ventaService.listarMetodosPago());
        model.addAttribute("metodosEntrega", ventaService.listarMetodosEntrega());
        model.addAttribute("repoProductos", productoService);
        return "registrador/producto-registro";
    }
    
    @GetMapping("/membresia/nuevo")
    public String mostrarFormularioMembresia(Model model){
        model.addAttribute("ventaMembresiaDTO", new VentaMembresiaDTO()); 
        model.addAttribute("membresias", membresiaService.listarTodos());
        
        // 4. ENVIAMOS LA LISTA DE HORARIOS A LA VISTA
        model.addAttribute("horarios", horarioMembresiaService.listarTodos()); 
        
        model.addAttribute("metodosPago", ventaService.listarMetodosPago());
        return "registrador/venta-membresia";
    }
    
    @PostMapping("/agregar")
    public String agregarProducto(@RequestParam Integer idProducto, @RequestParam Integer cantidad,
            @ModelAttribute("carrito") VentaProductoDTO carrito, RedirectAttributes redirectAttrs){
        
        if(cantidad <= 0){
            redirectAttrs.addFlashAttribute("error", "La cantidad debe ser mayor a 0.");
            return "redirect:/registrador/nuevo";
        }
        
        Optional<ItemVentaDTO> existingItem = carrito.getItem().stream()
                .filter(i -> i.getIdProducto().equals(idProducto)).findFirst();
        
        if(existingItem.isPresent()){
            existingItem.get().setCantidad(existingItem.get().getCantidad() + cantidad);
        } else {
            ItemVentaDTO newItem = new ItemVentaDTO();
            newItem.setIdProducto(idProducto);
            newItem.setCantidad(cantidad);
            carrito.getItem().add(newItem);
        }
        
        redirectAttrs.addFlashAttribute("mensaje", "Producto agregado al carrito");
        return "redirect:/registrador/nuevo";
    }
    
    @PostMapping("/quitar/{id}")
    public String quitarProducto(@PathVariable Integer id, @ModelAttribute("carrito") VentaProductoDTO carrito,
            RedirectAttributes redirectAttrs){
        carrito.getItem().removeIf(item -> item.getIdProducto().equals(id));
        redirectAttrs.addFlashAttribute("mensaje", "Producto quitado del carrito.");
        return "redirect:/registrador/nuevo";
    }
    
    @PostMapping("/finalizar")
    public String finalizarVenta(@ModelAttribute("carrito") VentaProductoDTO carrito, 
                                 Authentication auth,
                                 SessionStatus status, 
                                 RedirectAttributes redirectAttrs){
        if(carrito.getItem().isEmpty()){
            redirectAttrs.addFlashAttribute("error", "El carrito está vacío.");
            return "redirect:/registrador/nuevo";
        }
        try{
            String correo = auth.getName();
            Usuarios empleado = usuariosRepository.findByCorreo(correo).orElseThrow();
            Integer idEmpleado = empleado.getIdUsuario(); 

            ventaService.registrarVentaProducto(carrito, idEmpleado);
            String total = carrito.getMontoTotal().toString();
            
            status.setComplete(); 
            redirectAttrs.addFlashAttribute("exito", "Venta registrada con éxito. Total: S/ " + total);            
        } catch(Exception e){
            redirectAttrs.addFlashAttribute("error", "Error: " + e.getMessage());
            return "redirect:/registrador/nuevo";
        }
        return "redirect:/registrador/nuevo";
    }
    
    @PostMapping("/membresia/registrar")
public String registrarMembresia(
        @ModelAttribute("ventaMembresiaDTO") VentaMembresiaDTO ventaDTO,
        Authentication authentication,
        RedirectAttributes redirectAttrs) {
    try {

        // Log para depurar
        System.out.println("--- VALIDACIÓN DE MEMBRESÍA ---");
        System.out.println("Documento: " + ventaDTO.getDocumento());
        System.out.println("Plan: " + ventaDTO.getIdMembresia());
        System.out.println("Horario: " + ventaDTO.getIdHorario());
        System.out.println("--------------------------------");

        if (ventaDTO.getDocumento() == null || ventaDTO.getDocumento().isBlank() ||
            ventaDTO.getIdMembresia() == null ||
            ventaDTO.getIdHorario() == null) {

            redirectAttrs.addFlashAttribute("error", "Faltan datos obligatorios (Plan, Horario o Documento).");
            return "redirect:/registrador/membresia/nuevo";
        }

        String correoEmpleado = authentication.getName();
        Usuarios usuarioEmpleado = usuariosRepository.findByCorreo(correoEmpleado)
                .orElseThrow(() -> new Exception("Usuario registrador no encontrado"));
        
        ventaMembresiaService.registrarVentaCliente(ventaDTO, usuarioEmpleado.getIdUsuario());

        redirectAttrs.addFlashAttribute("exito", "Suscripción registrada con éxito.");
        return "redirect:/registrador/membresia/nuevo";

    } catch (Exception e) {
        redirectAttrs.addFlashAttribute("error", "Error: " + e.getMessage());
        return "redirect:/registrador/membresia/nuevo";
    }
}

    }
