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

    // Agora o jogador escolhe por onde começar: POST
    // http://localhost:8080/aventura/iniciar/2
    @PostMapping("/iniciar/{cenario}")
    public Aventura iniciar(@PathVariable int cenario) {
        return aventuraService.iniciarAventura(cenario);
    }

    // Joga o turno: POST http://localhost:8080/aventura/acao/1
    @PostMapping("/acao/{opcao}")
    public Aventura agir(@PathVariable int opcao) {
        return aventuraService.jogarTurno(opcao);
    }

    // Escolhe o próximo destino: POST http://localhost:8080/aventura/ir-para/3
    @PostMapping("/ir-para/{destino}")
    public Aventura irPara(@PathVariable int destino) {
        return aventuraService.irParaCenario(destino);
    }
}