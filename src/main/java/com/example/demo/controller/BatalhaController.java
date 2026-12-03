package com.example.demo.controller;

import com.example.demo.model.Batalha;
import com.example.demo.service.BatalhaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/batalha")
public class BatalhaController {

    @Autowired
    private BatalhaService batalhaService;

    // Inicia a batalha: POST http://localhost:8080/batalha/iniciar
    @PostMapping("/iniciar")
    public Batalha iniciar() {
        return batalhaService.iniciarBatalha();
    }

    // Joga o turno: POST http://localhost:8080/batalha/acao/1 (ou /2)
    @PostMapping("/acao/{opcao}")
    public Batalha jogarTurno(@PathVariable int opcao) {
        return batalhaService.executarAcao(opcao);
    }

    // Ver como está a luta no navegador: GET http://localhost:8080/batalha
    @GetMapping
    public Batalha status() {
        return batalhaService.verStatus();
    }
}