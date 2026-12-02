package com.example.demo.exception;

/**
 * Exceção lançada quando o personagem não possui vida suficiente para agir.
 */
public class VidaInsuficienteException extends RuntimeException {
    public VidaInsuficienteException(String mensagem) {
        super(mensagem);
    }
}