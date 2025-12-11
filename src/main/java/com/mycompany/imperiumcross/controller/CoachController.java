package com.mycompany.imperiumcross.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/coach")
public class CoachController {

    @GetMapping("/panel")
    public String panelCoach() {
        return "user/panel";
    }
}
