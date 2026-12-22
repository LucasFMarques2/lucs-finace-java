package br.com.lucksFinance.lucksFinance.controller;

import br.com.lucksFinance.lucksFinance.model.dtos.messageDTO.MessageResponseDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Rota publica e leve (nao acessa o banco), usada para manter o servidor ligado. */
@RestController
public class KeepAliveController {

    @GetMapping("/ligar")
    public ResponseEntity<MessageResponseDTO> ligar() {
        return ResponseEntity.ok(new MessageResponseDTO("Servidor ligado"));
    }
}
