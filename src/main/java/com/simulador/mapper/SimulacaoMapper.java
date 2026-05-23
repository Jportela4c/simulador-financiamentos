package com.simulador.mapper;

import com.simulador.domain.MemoriaCalculo;
import com.simulador.domain.Simulacao;
import com.simulador.dto.MemoriaCalculoDTO;
import com.simulador.dto.SimulacaoResponseDTO;

import java.util.ArrayList;
import java.util.List;

public final class SimulacaoMapper {

    private SimulacaoMapper() {
    }

    public static SimulacaoResponseDTO toResponse(Simulacao simulacao) {
        SimulacaoResponseDTO dto = new SimulacaoResponseDTO();
        dto.setId(simulacao.getId());
        dto.setValorInicial(simulacao.getValorInicial());
        dto.setTaxaJurosMensal(simulacao.getTaxaJurosMensal());
        dto.setPrazoMeses(simulacao.getPrazoMeses());
        dto.setValorTotalFinal(simulacao.getValorTotalFinal());
        dto.setValorTotalJuros(simulacao.getValorTotalJuros());
        dto.setCriadoEm(simulacao.getCriadoEm());
        dto.setMemoriaCalculo(toMemoriaList(simulacao.getMemoriaCalculo()));
        return dto;
    }

    private static List<MemoriaCalculoDTO> toMemoriaList(List<MemoriaCalculo> memorias) {
        List<MemoriaCalculoDTO> itens = new ArrayList<>();
        for (MemoriaCalculo memoria : memorias) {
            MemoriaCalculoDTO item = new MemoriaCalculoDTO();
            item.setMes(memoria.getMes());
            item.setSaldoInicial(memoria.getSaldoInicial());
            item.setValorJuros(memoria.getValorJuros());
            item.setSaldoFinal(memoria.getSaldoFinal());
            itens.add(item);
        }
        return itens;
    }
}

