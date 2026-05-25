package com.simulador.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(name = "MemoriaCalculo", description = "Linha da memoria de calculo mensal da simulacao")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemoriaCalculoDTO {

    @Schema(example = "1") private Integer mes;
    @Schema(example = "1000.00") private BigDecimal saldoInicial;
    @Schema(example = "15.00") private BigDecimal valorJuros;
    @Schema(example = "1015.00") private BigDecimal saldoFinal;

}
