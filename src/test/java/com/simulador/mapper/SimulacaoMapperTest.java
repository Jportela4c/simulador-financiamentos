package com.simulador.mapper;

import com.simulador.domain.MemoriaCalculo;
import com.simulador.domain.Simulacao;
import com.simulador.dto.SimulacaoRequestDTO;
import com.simulador.dto.SimulacaoResponseDTO;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class SimulacaoMapperTest {

    @Test
    void shouldMapRequestToEntity() {
        SimulacaoRequestDTO dto = new SimulacaoRequestDTO();
        dto.setValorInicial(new BigDecimal("1000.00"));
        dto.setTaxaJurosMensal(new BigDecimal("1.5"));
        dto.setPrazoMeses(12);

        Simulacao entity = SimulacaoMapper.toEntity(dto);

        assertEquals(new BigDecimal("1000.00"), entity.getValorInicial());
        assertEquals(new BigDecimal("1.5"), entity.getTaxaJurosMensal());
        assertEquals(12, entity.getPrazoMeses());
        assertNotNull(entity.getCriadoEm());
    }

    @Test
    void shouldMapEntityToResponse() {
        Simulacao entity = new Simulacao();
        entity.setId(1L);
        entity.setValorInicial(new BigDecimal("1000.00"));
        entity.setTaxaJurosMensal(new BigDecimal("1.5"));
        entity.setPrazoMeses(1);
        entity.setValorTotalFinal(new BigDecimal("1015.00"));
        entity.setValorTotalJuros(new BigDecimal("15.00"));
        entity.setCriadoEm(LocalDateTime.of(2026, 5, 19, 12, 0));

        MemoriaCalculo memoria = new MemoriaCalculo();
        memoria.setMes(1);
        memoria.setSaldoInicial(new BigDecimal("1000.00"));
        memoria.setValorJuros(new BigDecimal("15.00"));
        memoria.setSaldoFinal(new BigDecimal("1015.00"));
        entity.adicionarMemoria(memoria);

        SimulacaoResponseDTO dto = SimulacaoMapper.toResponse(entity);

        assertEquals(1L, dto.getId());
        assertEquals(new BigDecimal("1015.00"), dto.getValorTotalFinal());
        assertEquals(1, dto.getMemoriaCalculo().size());
        assertEquals(1, dto.getMemoriaCalculo().get(0).getMes());
    }
}

