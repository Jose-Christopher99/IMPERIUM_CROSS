package com.mycompany.imperiumcross.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PublicController {

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("isPublicPage", true);
        return "index";
    }

}
