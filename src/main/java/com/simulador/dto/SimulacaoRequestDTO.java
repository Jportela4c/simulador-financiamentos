package com.simulador.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(name = "SimulacaoRequest", description = "Payload para criar uma simulacao de financiamento")
@Getter
@Setter
@NoArgsConstructor
public class SimulacaoRequestDTO {

    @Schema(example = "1000.00")
    @NotNull(message = "valorInicial e obrigatorio")
    @DecimalMin(value = "0.01", message = "valorInicial deve ser no minimo 0.01")
    @Digits(integer = 17, fraction = 2, message = "valorInicial deve ter no maximo 2 casas decimais")
    private BigDecimal valorInicial;

    @Schema(example = "1.5")
    @NotNull(message = "taxaJurosMensal e obrigatoria")
    @DecimalMin(value = "0.0", message = "taxaJurosMensal deve ser maior ou igual a zero")
    @Digits(integer = 6, fraction = 4, message = "taxaJurosMensal deve ter no maximo 4 casas decimais")
    private BigDecimal taxaJurosMensal;

    @Schema(example = "12")
    @NotNull(message = "prazoMeses e obrigatorio")
    @Min(value = 1, message = "prazoMeses deve ser no minimo 1")
    private Integer prazoMeses;

}

