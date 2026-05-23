package com.simulador.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "ErrorResponse", description = "Resposta de erro da API")
@Getter
@Setter
@NoArgsConstructor
public class ErrorResponseDTO {

    @Schema(example = "404")
    private int status;

    @Schema(example = "Simulacao nao encontrada")
    private String mensagem;

    public ErrorResponseDTO(int status, String mensagem) {
        this.status = status;
        this.mensagem = mensagem;
    }
}

