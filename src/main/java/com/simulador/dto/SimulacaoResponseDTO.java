package com.simulador.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Schema(name = "SimulacaoResponse", description = "Resposta completa de uma simulacao com totais e memoria de calculo")
public class SimulacaoResponseDTO {

    @Schema(example = "1") private Long id;
    @Schema(example = "1000.00") private BigDecimal valorInicial;
    @Schema(example = "1.5") private BigDecimal taxaJurosMensal;
    @Schema(example = "12") private Integer prazoMeses;
    @Schema(example = "1195.62") private BigDecimal valorTotalFinal;
    @Schema(example = "195.62") private BigDecimal valorTotalJuros;
    @Schema(example = "2026-05-19T12:00:00") private LocalDateTime criadoEm;
    @Schema(description = "Evolucao mensal da simulacao")
    private List<MemoriaCalculoDTO> memoriaCalculo = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public BigDecimal getValorInicial() { return valorInicial; }
    public void setValorInicial(BigDecimal v) { this.valorInicial = v; }
    public BigDecimal getTaxaJurosMensal() { return taxaJurosMensal; }
    public void setTaxaJurosMensal(BigDecimal v) { this.taxaJurosMensal = v; }
    public Integer getPrazoMeses() { return prazoMeses; }
    public void setPrazoMeses(Integer v) { this.prazoMeses = v; }
    public BigDecimal getValorTotalFinal() { return valorTotalFinal; }
    public void setValorTotalFinal(BigDecimal v) { this.valorTotalFinal = v; }
    public BigDecimal getValorTotalJuros() { return valorTotalJuros; }
    public void setValorTotalJuros(BigDecimal v) { this.valorTotalJuros = v; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(LocalDateTime v) { this.criadoEm = v; }
    public List<MemoriaCalculoDTO> getMemoriaCalculo() { return memoriaCalculo; }
    public void setMemoriaCalculo(List<MemoriaCalculoDTO> v) { this.memoriaCalculo = v; }
}

