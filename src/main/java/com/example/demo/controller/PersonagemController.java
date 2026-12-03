package com.example.demo.controller;

import com.example.demo.model.Personagem;
import com.example.demo.service.PersonagemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/personagem")
public class PersonagemController {

    @Autowired
    private PersonagemService personagemService;

    @GetMapping
    public Personagem buscarPersonagem() {
        return personagemService.buscarPersonagem();
    }

    @GetMapping("/todos")
    public List<Personagem> listarPersonagens() {
        return personagemService.listarPersonagens();
    }

    @PostMapping("/selecionar/{nome}")
    public Personagem selecionarPersonagem(@PathVariable String nome) {
        return personagemService.selecionarPersonagem(nome);
    }

    @PostMapping("/dano/{dano}")
    public Personagem receberDano(@PathVariable int dano) {
        return personagemService.receberDano(dano);
    }

    @PostMapping("/recuperar/{quantidade}")
    public Personagem recuperarVida(@PathVariable int quantidade) {
        return personagemService.recuperarVida(quantidade);
    }
}