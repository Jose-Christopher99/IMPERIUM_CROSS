package com.mycompany.imperiumcross.controller;

import com.mycompany.imperiumcross.model.CategoriaProducto;
import com.mycompany.imperiumcross.model.Producto;
import com.mycompany.imperiumcross.model.Promocion;
import com.mycompany.imperiumcross.service.CategoriaProductoService;
import com.mycompany.imperiumcross.service.ProductoService;
import com.mycompany.imperiumcross.service.PromocionService;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.ui.Model;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;
import java.util.UUID;

@Controller
@RequestMapping("/admin/productos")
public class ProductoController {

    private final ProductoService productoService;
    private final CategoriaProductoService categoriaService;
    private final PromocionService promocionService;

    private final String UPLOAD_DIR = System.getProperty("user.dir") + "/uploads/productos/";

    public ProductoController(
            ProductoService productoService,
            CategoriaProductoService categoriaService,
            PromocionService promocionService
    ) {
        this.productoService = productoService;
        this.categoriaService = categoriaService;
        this.promocionService = promocionService;
    }

    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.setDisallowedFields("imagen");
    }

    @GetMapping
    public String listarProductos(Model model) {
        model.addAttribute("productos", productoService.listarTodos());
        return "admin/productos";
    }

    @GetMapping("/nuevo")
    public String nuevoProducto(Model model) {
        model.addAttribute("producto", new Producto());
        model.addAttribute("categorias", categoriaService.listarTodos());
        model.addAttribute("promociones", promocionService.listarTodos());
        return "admin/formProductos";
    }

    @GetMapping("/editar/{id}")
    public String editarProducto(@PathVariable Integer id, Model model) {
        Optional<Producto> op = productoService.buscarPorId(id);
        if (op.isEmpty()) return "redirect:/admin/productos";

        model.addAttribute("producto", op.get());
        model.addAttribute("categorias", categoriaService.listarTodos());
        model.addAttribute("promociones", promocionService.listarTodos());
        return "admin/formProductos";
    }

    @PostMapping("/guardar")
    @ResponseBody
    public String guardarProducto(
            @ModelAttribute Producto producto,
            @RequestParam(value="file", required=false) MultipartFile file,
            @RequestParam Integer categoriaId,
            @RequestParam(required=false) Integer promocionId
    ) {

        try {

            CategoriaProducto categoria = categoriaService.buscarPorId(categoriaId)
                    .orElseThrow();
            producto.setCategoria(categoria);

            if (promocionId != null && promocionId > 0) {
                Promocion promo = promocionService.buscarPorId(promocionId).orElse(null);
                producto.setPromocion(promo);
            } else {
                producto.setPromocion(null);
            }

            if (file != null && !file.isEmpty()) {

                if (producto.getIdProducto() != null) {
                    productoService.buscarPorId(producto.getIdProducto()).ifPresent(p -> {
                        if (p.getImagen() != null) {
                            File old = new File(UPLOAD_DIR + p.getImagen());
                            if (old.exists()) old.delete();
                        }
                    });
                }

                String nombreArchivo = UUID.randomUUID() + "_" + file.getOriginalFilename();
                Path ruta = Paths.get(UPLOAD_DIR + nombreArchivo);
                Files.copy(file.getInputStream(), ruta);

                producto.setImagen(nombreArchivo);
            }

            productoService.guardar(producto);

            return "OK";

        } catch (Exception e) {
            e.printStackTrace();
            return "ERROR";
        }
    }

    // ELIMINAR
    @PostMapping("/eliminar/{id}")
    @ResponseBody
    public String eliminarProducto(@PathVariable Integer id) {
        try {
            Optional<Producto> op = productoService.buscarPorId(id);

            if (op.isPresent() && op.get().getImagen() != null) {
                File f = new File(UPLOAD_DIR + op.get().getImagen());
                if (f.exists()) f.delete();
            }

            productoService.eliminar(id);
            return "OK";

        } catch (Exception e) {
            return "ERROR";
        }
    }
}
