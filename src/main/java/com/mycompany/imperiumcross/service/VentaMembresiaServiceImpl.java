package com.mycompany.imperiumcross.service;

import com.mycompany.imperiumcross.dto.VentaMembresiaDTO;
import com.mycompany.imperiumcross.model.HorarioMembresia;
import com.mycompany.imperiumcross.model.Membresia;
import com.mycompany.imperiumcross.model.MembresiaActivada;
import com.mycompany.imperiumcross.model.MetodoPago;
import com.mycompany.imperiumcross.model.OrdenVenta;
import com.mycompany.imperiumcross.model.Persona;
import com.mycompany.imperiumcross.model.Roles;
import com.mycompany.imperiumcross.model.Usuarios;
import com.mycompany.imperiumcross.repository.HorarioMembresiaRepository;
import com.mycompany.imperiumcross.repository.MembresiaActivadaRepository;
import com.mycompany.imperiumcross.repository.MembresiaRepository;
import com.mycompany.imperiumcross.repository.MetodoPagoRepository;
import com.mycompany.imperiumcross.repository.OrdenVentaRepository;
import com.mycompany.imperiumcross.repository.PersonaRepository;
import com.mycompany.imperiumcross.repository.RolRepository;
import com.mycompany.imperiumcross.repository.UsuarioRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VentaMembresiaServiceImpl implements VentaMembresiaService{
    private final PersonaRepository personaRepository;
    private final UsuarioRepository usuariosRepository;
    private final OrdenVentaRepository ordenVentaRepository;
    private final MembresiaActivadaRepository activadaRepository;
    private final MembresiaRepository membresiaRepository;
    private final HorarioMembresiaRepository horarioRepository;
    private final MetodoPagoRepository metodoPagoRepository;
    private final RolRepository rolesRepository;
    private final PasswordEncoder passwordEncoder;

    public VentaMembresiaServiceImpl(PersonaRepository personaRepository, UsuarioRepository usuariosRepository, OrdenVentaRepository ordenVentaRepository, MembresiaActivadaRepository activadaRepository, MembresiaRepository membresiaRepository, HorarioMembresiaRepository horarioRepository, MetodoPagoRepository metodoPagoRepository, RolRepository rolesRepository, PasswordEncoder passwordEncoder) {
        this.personaRepository = personaRepository;
        this.usuariosRepository = usuariosRepository;
        this.ordenVentaRepository = ordenVentaRepository;
        this.activadaRepository = activadaRepository;
        this.membresiaRepository = membresiaRepository;
        this.horarioRepository = horarioRepository;
        this.metodoPagoRepository = metodoPagoRepository;
        this.rolesRepository = rolesRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    @Override
    @Transactional
    public OrdenVenta registrarVentaCliente(VentaMembresiaDTO ventaDTO, Integer idEmpleado) throws Exception {
        Membresia membresia = membresiaRepository.findById(ventaDTO.getIdMembresia()).orElseThrow(
                ()-> new Exception("Membresia no encontrada."));
        HorarioMembresia horario= horarioRepository.findById(ventaDTO.getIdHorario()).orElseThrow(
                ()-> new Exception("Horario no encontrado."));
        MetodoPago metodoPago= metodoPagoRepository.findById(ventaDTO.getIdMetodoPago()).orElseThrow(
                ()-> new Exception ("Metodo de pago no encontrado"));
        Persona empleado = personaRepository.findById(idEmpleado).orElseThrow(
                ()-> new Exception("Empleado no encontrado"));
        
        //REGISTRAMOS O BUSCAMOS CLIENTE Y EL USUARIO
        Optional<Persona> personaExiste= personaRepository.findByDocumento(ventaDTO.getDocumento());
        Persona clientePersona;
        Usuarios clienteUsuario;
        
        if(personaExiste.isPresent()){
            //SI EL CLIENTE YA EXISTE; ENTONCES, SE PROCEDERA A VERIFICAR SI CUENTA CON UN USUARIO
            clientePersona= personaExiste.get();
            clienteUsuario= usuariosRepository.findByPersona(clientePersona).orElseThrow(
                    ()-> new Exception("Persona encontrada sin cuenta de Usuario"));
        }else{
            clientePersona= crearPersona(ventaDTO);
            clienteUsuario= crearUsuarioCliente(clientePersona, ventaDTO.getCorreo());
        }
        //SE CREA EL ORDEN DE LA VENTA
        OrdenVenta orden= new OrdenVenta();
        orden.setCliente(clientePersona);
        orden.setEmpleado(empleado);
        orden.setFechaVenta(LocalDate.now());
        orden.setHoraVenta(LocalTime.now());
        orden.setMontoTotal(membresia.getPrecioMembresia());
        orden.setNotaInterna(ventaDTO.getNotaInterna());
        orden.setEstado(true);
        ordenVentaRepository.save(orden);
        
        //AHORA CREAMOS LA MEMBRESIA ACTIVADA
        MembresiaActivada activacion= new MembresiaActivada();
        activacion.setOrdenVenta(orden);
        activacion.setCliente(clientePersona);
        activacion.setEmpleado(empleado);
        activacion.setMembresia(membresia);
        activacion.setHorarioMembresia(horario);
        LocalDate fechaInicio = LocalDate.now();
        LocalDate fechaFin = fechaInicio.plusDays(membresia.getDuracionDias());
        activacion.setFechaInicio(fechaInicio);
        activacion.setFechaFin(fechaFin);
        activacion.setEstado(true);
        activadaRepository.save(activacion);
        return orden;
    }
    
    private Persona crearPersona(VentaMembresiaDTO ventaDTO) {
        Persona nuevo= new Persona();
        nuevo.setDocumento(ventaDTO.getDocumento());
        nuevo.setTipoDoc(ventaDTO.getTipoDoc());
        nuevo.setNombre(ventaDTO.getNombre());
        nuevo.setApellidoP(ventaDTO.getApellidoP());
        nuevo.setApellidoM(ventaDTO.getApellidoM());
        nuevo.setTelefono(ventaDTO.getTelefono());
        return personaRepository.save(nuevo);
        
    }
    
    private Usuarios crearUsuarioCliente(Persona persona, String correo){
        Roles rolCliente= rolesRepository.findByNombreRol("CLIENTE");
        Usuarios nuevo= new Usuarios();
        nuevo.setPersona(persona);
        nuevo.setRol(rolCliente);
        nuevo.setCorreo(correo);
        String contraTemp= persona.getDocumento();
        String contraHasheada= passwordEncoder.encode(contraTemp);
        nuevo.setContrasena(contraHasheada);
        return usuariosRepository.save(nuevo);
    }
    
}
