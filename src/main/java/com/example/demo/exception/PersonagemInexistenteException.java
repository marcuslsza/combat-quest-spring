package com.example.demo.exception;

/**
 * Exceção lançada quando um personagem não é encontrado na memória.
 */
public class PersonagemInexistenteException extends RuntimeException {
    public PersonagemInexistenteException(String mensagem) {
        super(mensagem);
    }
}