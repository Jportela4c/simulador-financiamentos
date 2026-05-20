package com.simulador.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(name = "SimulacaoRequest", description = "Payload para criar uma simulacao de financiamento")
public class SimulacaoRequestDTO {

    @Schema(example = "1000.00")
    @NotNull(message = "valorInicial e obrigatorio")
    @DecimalMin(value = "0.01", message = "valorInicial deve ser maior que zero")
    private BigDecimal valorInicial;

    @Schema(example = "1.5")
    @NotNull(message = "taxaJurosMensal e obrigatoria")
    @DecimalMin(value = "0.0", inclusive = false, message = "taxaJurosMensal deve ser maior que zero")
    private BigDecimal taxaJurosMensal;

    @Schema(example = "12")
    @NotNull(message = "prazoMeses e obrigatorio")
    @Min(value = 1, message = "prazoMeses deve ser no minimo 1")
    private Integer prazoMeses;

    public BigDecimal getValorInicial() { return valorInicial; }
    public void setValorInicial(BigDecimal valorInicial) { this.valorInicial = valorInicial; }
    public BigDecimal getTaxaJurosMensal() { return taxaJurosMensal; }
    public void setTaxaJurosMensal(BigDecimal taxaJurosMensal) { this.taxaJurosMensal = taxaJurosMensal; }
    public Integer getPrazoMeses() { return prazoMeses; }
    public void setPrazoMeses(Integer prazoMeses) { this.prazoMeses = prazoMeses; }
}

