package com.mycompany.imperiumcross.controller;

import com.mycompany.imperiumcross.model.Producto;
import com.mycompany.imperiumcross.service.ProductoService;
import com.mycompany.imperiumcross.service.CategoriaProductoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class ProductoPublicController {

    private final ProductoService productoService;
    private final CategoriaProductoService categoriaService;

    public ProductoPublicController(ProductoService productoService,
            CategoriaProductoService categoriaService) {
        this.productoService = productoService;
        this.categoriaService = categoriaService;
    }

    @GetMapping("/productos")
    public String verCatalogoProductos(Model model) {

        List<Producto> activos = productoService.listarActivosConStock();

        List<Producto> conImagen = activos.stream()
                .filter(p -> p.getImagen() != null && !p.getImagen().isBlank())
                .toList();

        List<Producto> aleatorios = new java.util.ArrayList<>(conImagen);
        java.util.Collections.shuffle(aleatorios);

        List<Producto> destacados = aleatorios.size() > 5
                ? aleatorios.subList(0, 5)
                : aleatorios;

        model.addAttribute("productos", activos);
        model.addAttribute("productosDestacados", destacados);
        model.addAttribute("categorias", categoriaService.listarTodos());
        model.addAttribute("isPublicPage", true);

        return "productos";
    }

}
