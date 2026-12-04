package com.casanova.bffagendadortarefas.infrastructure.client.config;

import com.casanova.bffagendadortarefas.infrastructure.exceptions.BusinessExceptiom;
import com.casanova.bffagendadortarefas.infrastructure.exceptions.ConflictException;
import com.casanova.bffagendadortarefas.infrastructure.exceptions.IllegalArgumentException;
import com.casanova.bffagendadortarefas.infrastructure.exceptions.ResourceNotFoundException;
import com.casanova.bffagendadortarefas.infrastructure.exceptions.UnauthorizedExceptiom;
import feign.Response;
import feign.codec.ErrorDecoder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

public class FeingError implements ErrorDecoder {

    @Override
    public Exception decode(String methodKey, Response response) {
        String mensagemErro = extrairMensagemErro(response);

        return switch (response.status()) {
            case 400 -> new IllegalArgumentException("Erro: " + mensagemErro);
            case 401 -> new UnauthorizedExceptiom("Erro: " + mensagemErro);
            case 403 -> new UnauthorizedExceptiom("Acesso negado: " + mensagemErro);
            case 404 -> new ResourceNotFoundException("Recurso não encontrado: " + mensagemErro);
            case 409 -> new ConflictException("Conflito: " + mensagemErro);
            default -> new BusinessExceptiom("Erro na integração: " + mensagemErro);
        };
    }

    private String extrairMensagemErro(Response response) {
        try {
            if (Objects.isNull(response.body())) {
                return "";
            }
            return new String(response.body().asInputStream().readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new BusinessExceptiom("Falha ao ler resposta de erro do microsserviço.", e);
        }
    }
}
