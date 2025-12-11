package com.mycompany.imperiumcross.controller;

import com.mycompany.imperiumcross.service.ClaseProgramadaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/horarios")
public class ClaseProgramadaUsuarioController {

    private final ClaseProgramadaService claseService;

    public ClaseProgramadaUsuarioController(ClaseProgramadaService claseService){
        this.claseService = claseService;
    }

    @GetMapping
    public String verHorarios(Model model){
        model.addAttribute("dias",
            List.of("Lunes","Martes","Miércoles","Jueves","Viernes","Sábado","Domingo")
        );
        return "user/horarios";
    }
}
