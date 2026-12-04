package com.casanova.bffagendadortarefas.infrastructure.client;


import com.casanova.bffagendadortarefas.business.dto.In.ComunicacaoInDTO;
import com.casanova.bffagendadortarefas.business.dto.Out.ComunicacaoOutDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "comunicacao", url = "${comunicacao.url}")
public interface ComunicacaoClient {

    @PostMapping("/comunicacao/agendar")
    ComunicacaoOutDTO agendarComunicacao(@RequestBody ComunicacaoInDTO dto,
                                         @RequestHeader("Authorization") String token);

    @GetMapping("/comunicacao")
    List<ComunicacaoOutDTO> buscarStatus(@RequestParam("emailDestinatario") String emailDestinatario,
                                         @RequestHeader("Authorization") String token);

    @PatchMapping("/comunicacao/cancelar/{id}")
    ComunicacaoOutDTO cancelarStatus(@PathVariable("id") Long id,
                                     @RequestHeader("Authorization") String token);
}
