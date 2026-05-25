package com.simulador.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Schema(name = "SimulacaoResponse", description = "Resposta completa de uma simulacao com totais e memoria de calculo")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SimulacaoResponseDTO {

    @Schema(example = "1") private Long id;
    @Schema(example = "1000.00") private BigDecimal valorInicial;
    @Schema(example = "1.5") private BigDecimal taxaJurosMensal;
    @Schema(example = "12") private Integer prazoMeses;
    @Schema(example = "1195.62") private BigDecimal valorTotalFinal;
    @Schema(example = "195.62") private BigDecimal valorTotalJuros;
    @Schema(example = "2026-05-19T12:00:00Z") private Instant criadoEm;
    @Schema(description = "Evolucao mensal da simulacao")
    @Builder.Default
    private List<MemoriaCalculoDTO> memoriaCalculo = new ArrayList<>();

}
