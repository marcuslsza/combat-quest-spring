package com.example.demo.exception;

/**
 * Exceção lançada quando o item solicitado não existe no inventário.
 */
public class ItemIndisponivelException extends RuntimeException {
    public ItemIndisponivelException(String mensagem) {
        super(mensagem);
    }
}