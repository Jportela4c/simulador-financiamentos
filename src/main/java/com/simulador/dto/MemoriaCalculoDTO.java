package com.simulador.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(name = "MemoriaCalculo", description = "Linha da memoria de calculo mensal da simulacao")
public class MemoriaCalculoDTO {

    @Schema(example = "1") private Integer mes;
    @Schema(example = "1000.00") private BigDecimal saldoInicial;
    @Schema(example = "15.00") private BigDecimal valorJuros;
    @Schema(example = "1015.00") private BigDecimal saldoFinal;

    public Integer getMes() { return mes; }
    public void setMes(Integer mes) { this.mes = mes; }
    public BigDecimal getSaldoInicial() { return saldoInicial; }
    public void setSaldoInicial(BigDecimal v) { this.saldoInicial = v; }
    public BigDecimal getValorJuros() { return valorJuros; }
    public void setValorJuros(BigDecimal v) { this.valorJuros = v; }
    public BigDecimal getSaldoFinal() { return saldoFinal; }
    public void setSaldoFinal(BigDecimal v) { this.saldoFinal = v; }
}

