package com.example.demo.controller;

import com.example.demo.model.Aventura;
import com.example.demo.service.AventuraService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/aventura")
public class AventuraController {

    @Autowired
    private AventuraService aventuraService;

    @PostMapping("/iniciar")
    public Aventura iniciar() {
        return aventuraService.iniciarAventura();
    }

    @PostMapping("/acao/{opcao}")
    public Aventura agir(@PathVariable int opcao) {
        return aventuraService.jogarTurno(opcao);
    }

    @PostMapping("/escolher/{direcao}")
    public Aventura escolher(@PathVariable String direcao) {
        return aventuraService.escolherCaminho(direcao);
    }

    @PostMapping("/avancar")
    public Aventura avancar() {
        return aventuraService.avancarCenario();
    }

    @GetMapping
    public Aventura status() {
        return aventuraService.verAventura();
    }
}