package com.simulador.mapper;

import com.simulador.domain.MemoriaCalculo;
import com.simulador.domain.Simulacao;
import com.simulador.dto.MemoriaCalculoDTO;
import com.simulador.dto.SimulacaoResponseDTO;

import java.util.List;
import java.util.stream.Collectors;

public final class SimulacaoMapper {

    private SimulacaoMapper() {
    }

    public static SimulacaoResponseDTO toResponse(Simulacao simulacao) {
        return SimulacaoResponseDTO.builder()
                .id(simulacao.getId())
                .valorInicial(simulacao.getValorInicial())
                .taxaJurosMensal(simulacao.getTaxaJurosMensal())
                .prazoMeses(simulacao.getPrazoMeses())
                .valorTotalFinal(simulacao.getValorTotalFinal())
                .valorTotalJuros(simulacao.getValorTotalJuros())
                .criadoEm(simulacao.getCriadoEm())
                .memoriaCalculo(toMemoriaList(simulacao.getMemoriaCalculo()))
                .build();
    }

    private static List<MemoriaCalculoDTO> toMemoriaList(List<MemoriaCalculo> memorias) {
        return memorias.stream()
                .map(memoria -> MemoriaCalculoDTO.builder()
                        .mes(memoria.getMes())
                        .saldoInicial(memoria.getSaldoInicial())
                        .valorJuros(memoria.getValorJuros())
                        .saldoFinal(memoria.getSaldoFinal())
                        .build())
                .collect(Collectors.toList());
    }
}
