package com.example.demo.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/**
 * Trata as exceções da aplicação e retorna respostas HTTP padronizadas.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(PersonagemInexistenteException.class)
    public ResponseEntity<Map<String, String>> handlePersonagemInexistente(PersonagemInexistenteException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("erro", "Personagem inexistente", "mensagem", ex.getMessage()));
    }

    @ExceptionHandler({
            VidaInsuficienteException.class,
            ItemIndisponivelException.class,
            IllegalArgumentException.class,
            IllegalStateException.class
    })
    public ResponseEntity<Map<String, String>> handleRegraNegocio(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("erro", "Ação inválida", "mensagem", ex.getMessage()));
    }
}