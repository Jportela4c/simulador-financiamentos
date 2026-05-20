package com.simulador.mapper;

import com.simulador.domain.MemoriaCalculo;
import com.simulador.domain.Simulacao;
import com.simulador.dto.MemoriaCalculoDTO;
import com.simulador.dto.SimulacaoRequestDTO;
import com.simulador.dto.SimulacaoResponseDTO;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class SimulacaoMapper {

    private SimulacaoMapper() {
    }

    public static Simulacao toEntity(SimulacaoRequestDTO dto) {
        Simulacao s = new Simulacao();
        s.setValorInicial(dto.getValorInicial());
        s.setTaxaJurosMensal(dto.getTaxaJurosMensal());
        s.setPrazoMeses(dto.getPrazoMeses());
        s.setCriadoEm(LocalDateTime.now());
        return s;
    }

    public static SimulacaoResponseDTO toResponse(Simulacao s) {
        SimulacaoResponseDTO dto = new SimulacaoResponseDTO();
        dto.setId(s.getId());
        dto.setValorInicial(s.getValorInicial());
        dto.setTaxaJurosMensal(s.getTaxaJurosMensal());
        dto.setPrazoMeses(s.getPrazoMeses());
        dto.setValorTotalFinal(s.getValorTotalFinal());
        dto.setValorTotalJuros(s.getValorTotalJuros());
        dto.setCriadoEm(s.getCriadoEm());
        dto.setMemoriaCalculo(toMemoriaList(s.getMemoriaCalculo()));
        return dto;
    }

    private static List<MemoriaCalculoDTO> toMemoriaList(List<MemoriaCalculo> lista) {
        List<MemoriaCalculoDTO> itens = new ArrayList<>();
        for (MemoriaCalculo m : lista) {
            MemoriaCalculoDTO d = new MemoriaCalculoDTO();
            d.setMes(m.getMes());
            d.setSaldoInicial(m.getSaldoInicial());
            d.setValorJuros(m.getValorJuros());
            d.setSaldoFinal(m.getSaldoFinal());
            itens.add(d);
        }
        return itens;
    }
}

