package com.mycompany.imperiumcross.service;

import com.mycompany.imperiumcross.dto.ItemVentaDTO;
import com.mycompany.imperiumcross.dto.VentaProductoDTO;
import com.mycompany.imperiumcross.model.DetalleVenta;
import com.mycompany.imperiumcross.model.MetodoEntrega;
import com.mycompany.imperiumcross.model.MetodoPago;
import com.mycompany.imperiumcross.model.OrdenVenta;
import com.mycompany.imperiumcross.model.Persona;
import com.mycompany.imperiumcross.model.Producto;
import com.mycompany.imperiumcross.model.Roles;
import com.mycompany.imperiumcross.model.Usuarios;
import com.mycompany.imperiumcross.repository.MetodoEntregaRepository;
import com.mycompany.imperiumcross.repository.MetodoPagoRepository;
import com.mycompany.imperiumcross.repository.OrdenVentaRepository;
import com.mycompany.imperiumcross.repository.PersonaRepository;
import com.mycompany.imperiumcross.repository.ProductoRepository;
import com.mycompany.imperiumcross.repository.RolRepository;
import com.mycompany.imperiumcross.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class VentaServiceImpl implements VentaService{
    private final PersonaRepository personaRepository;
    private final RolRepository rolesRepository;
    private final UsuarioRepository usuariosRepository;
    private final ProductoRepository productoRepository;
    private final OrdenVentaRepository ordenVentaRepository;
    private final MetodoPagoRepository metodoPagoRepository;
    private final MetodoEntregaRepository metodoEntregaRepository;
    private final PasswordEncoder passwordEncoder;
    private static final String ROL_CLIENTE="CLIENTE";
    private static final String ESTADO_DETALLE_COMPLETADO="Completado";

    public VentaServiceImpl(PasswordEncoder passwordEncoder,PersonaRepository personaRepositoy, RolRepository rolesRepository, UsuarioRepository usuariosRepository, ProductoRepository productoRepository, OrdenVentaRepository ordenVentaRepository, MetodoPagoRepository metodoPagoRepository, MetodoEntregaRepository metodoEntregaRepository) {
        this.personaRepository = personaRepositoy;
        this.rolesRepository = rolesRepository;
        this.usuariosRepository = usuariosRepository;
        this.productoRepository = productoRepository;
        this.ordenVentaRepository = ordenVentaRepository;
        this.metodoPagoRepository = metodoPagoRepository;
        this.metodoEntregaRepository = metodoEntregaRepository;
        this.passwordEncoder= passwordEncoder;
    }
    
    private Persona obtenerOcrearCliente(VentaProductoDTO ventaDTO){
        Optional<Persona> optionalPersona= personaRepository.findByDocumento(ventaDTO.getDocumento());
        if(optionalPersona.isPresent()){
            return optionalPersona.get();
        }
        Persona cliente= new Persona();
        cliente.setDocumento(ventaDTO.getDocumento());
        cliente.setTipoDoc(ventaDTO.getTipoDoc());
        cliente.setNombre(ventaDTO.getNombre());
        cliente.setApellidoP(ventaDTO.getApellidoP());
        cliente.setApellidoM(ventaDTO.getApellidoM());
        cliente.setTelefono(ventaDTO.getTelefono());
        cliente= personaRepository.save(cliente);
        
        Roles rolCliente= rolesRepository.findByNombreRol(ROL_CLIENTE);
        Usuarios nuevo = new Usuarios();
        nuevo.setPersona(cliente);
        nuevo.setRol(rolCliente);
        nuevo.setCorreo(ventaDTO.getDocumento()+"@imperiumcross.com");//CREA UN CORREO TEMPORAL QUE PUEDE MODIFICARSE POSTERIORMENTE EN SU PERFIL DE USUARIO
        nuevo.setContrasena(passwordEncoder.encode(ventaDTO.getDocumento()));//CONTRASEÑA TEMPORAL QUE PUEDE MODIFICARSE POSTERIORMENTE EN SU PERFIL DE USUARIO
        usuariosRepository.save(nuevo);
        return cliente;
    }
    
    private BigDecimal calcularPrecioFinal(Producto producto){
        BigDecimal precio= producto.getPrecioUnitario();
        if(producto.getPromocion()!=null && producto.getPromocion().getEstado()){
            BigDecimal porcentaje = producto.getPromocion().getPorcentajeDescto();
            BigDecimal dscto= precio.multiply(porcentaje.divide(new BigDecimal(100)));
            precio = precio.subtract(dscto);
        }
        return precio;        
    }
    
    @Transactional
    @Override
    public OrdenVenta registrarVentaProducto(VentaProductoDTO ventaDTO, Integer idEmpleado) throws Exception {
        if(ventaDTO.getItem().isEmpty()){
            throw new IllegalArgumentException("El carrito de ventas no puede estar vacio.");
        }
        //OBTENER O CREAR AL CLIENTE Y EL EMPLEADO
        Persona Cliente = obtenerOcrearCliente(ventaDTO);
        Persona registrador= personaRepository.findById(idEmpleado).orElseThrow(
                ()-> new Exception("Empleado con ID "+idEmpleado+" no encontrado"));
        MetodoPago metodoPago = metodoPagoRepository.findById(ventaDTO.getIdMetodoPago()).orElseThrow(
                ()-> new Exception("Metodo de pago no valido"));
        //AHORA PROCEDEREMOS A CREAR LA ORDEN DE VENTA
        OrdenVenta orden= new OrdenVenta();
        orden.setCliente(Cliente);
        orden.setEmpleado(registrador);
        orden.setFechaVenta(LocalDate.now());
        orden.setHoraVenta(LocalTime.now());
        orden.setMetodoPago(metodoPago);
        orden.setEstadoDetalle(ESTADO_DETALLE_COMPLETADO);
        orden.setNotaInterna(ventaDTO.getNotaInterna());
        orden.setEstado(true);
        BigDecimal montoTotal= BigDecimal.ZERO;
        List<DetalleVenta> detalles= new ArrayList();
        //PROCEDEMOS A PROCESAR LOS DETALLES DE LA VENTA GENERADA, CALCULAR LA TOTALIDAD DEL PAGO Y ACTUALIZAR STOCK
        for(ItemVentaDTO itemDTO:ventaDTO.getItem()){
            Producto producto= productoRepository.findById(itemDTO.getIdProducto()).orElseThrow(
                    ()-> new Exception("Producto con id "+ itemDTO.getIdProducto()+" no encontrado"));
            Integer cantidad = itemDTO.getCantidad();
            if(producto.getStock()==null||producto.getStock()<cantidad){
                throw new Exception("Stock insuficiente para el producto");
            }
            BigDecimal precioFinal= calcularPrecioFinal(producto);
            BigDecimal subtotal= precioFinal.multiply(BigDecimal.valueOf(cantidad));
            montoTotal= montoTotal.add(subtotal);
            //PROCEDEMOS A CREAR EL DETALLE DE LA VENTA
            DetalleVenta detalle= new DetalleVenta();
            detalle.setOrden(orden);
            detalle.setProducto(producto);
            detalle.setCantidad(cantidad);
            detalle.setPrecioUnitario(precioFinal);
            detalle.setEstadoDetalle(ESTADO_DETALLE_COMPLETADO);
            detalle.setEstado(true);
            detalles.add(detalle);
            //UNA VEZ REALIZADA LA VENTA ACTUALIZAMOS EL STOCK
            producto.setStock(producto.getStock()-cantidad);
            productoRepository.save(producto);
        }
        orden.setMontoTotal(montoTotal);
        orden.setDetalles(detalles);
        ventaDTO.setMontoTotal(montoTotal);
        //GUARDAMOS EL ORDEN DE VENTA
        return ordenVentaRepository.save(orden);
    }

    @Override
    public List<MetodoPago> listarMetodosPago() {
        return metodoPagoRepository.findAll();
    }

    @Override
    public List<MetodoEntrega> listarMetodosEntrega() {
        return metodoEntregaRepository.findAll();
    }
    
}
