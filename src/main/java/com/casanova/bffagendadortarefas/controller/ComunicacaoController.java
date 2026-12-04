package com.casanova.bffagendadortarefas.controller;

import com.casanova.bffagendadortarefas.business.ComunicacaoService;
import com.casanova.bffagendadortarefas.business.dto.In.ComunicacaoInDTO;
import com.casanova.bffagendadortarefas.business.dto.Out.ComunicacaoOutDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/comunicacao")
@RequiredArgsConstructor
@Tag(name = "Comunicação (SMS / E-mail)", description = "Agendamento e consulta de disparos de SMS e notificações")
@SecurityRequirement(name = "bearerAuth")
public class ComunicacaoController {

    private final ComunicacaoService comunicacaoService;

    @PostMapping("/agendar")
    @Operation(summary = "Agendar ou disparar SMS/Notificação")
    public ResponseEntity<ComunicacaoOutDTO> agendar(
            @RequestBody ComunicacaoInDTO dto,
            @Parameter(hidden = true)
            @RequestHeader(name = "Authorization", required = false) String token) {
        return ResponseEntity.ok(comunicacaoService.agendar(dto, token));
    }

    @GetMapping
    @Operation(summary = "Consultar histórico de comunicações por e-mail")
    public ResponseEntity<List<ComunicacaoOutDTO>> buscarStatus(
            @RequestParam String emailDestinatario,
            @Parameter(hidden = true)
            @RequestHeader(name = "Authorization", required = false) String token) {
        return ResponseEntity.ok(comunicacaoService.buscarPorEmail(emailDestinatario, token));
    }

    @PatchMapping("/cancelar/{id}")
    @Operation(summary = "Cancelar comunicação agendada pelo ID")
    public ResponseEntity<ComunicacaoOutDTO> cancelar(
            @PathVariable Long id,
            @Parameter(hidden = true)
            @RequestHeader(name = "Authorization", required = false) String token) {
        return ResponseEntity.ok(comunicacaoService.cancelar(id, token));
    }
}

