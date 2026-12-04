package com.casanova.bffagendadortarefas.business;

import com.casanova.bffagendadortarefas.business.dto.In.ComunicacaoInDTO;
import com.casanova.bffagendadortarefas.business.dto.Out.ComunicacaoOutDTO;
import com.casanova.bffagendadortarefas.infrastructure.client.ComunicacaoClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ComunicacaoService {

    private final ComunicacaoClient comunicacaoClient;

    public ComunicacaoOutDTO agendar(ComunicacaoInDTO dto, String token) {
        return comunicacaoClient.agendarComunicacao(dto, token);
    }

    public List<ComunicacaoOutDTO> buscarPorEmail(String emailDestinatario, String token) {
        return comunicacaoClient.buscarStatus(emailDestinatario, token);
    }

    public ComunicacaoOutDTO cancelar(Long id, String token) {
        return comunicacaoClient.cancelarStatus(id, token);
    }



}
