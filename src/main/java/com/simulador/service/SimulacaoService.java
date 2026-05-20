package com.simulador.service;

import com.simulador.domain.MemoriaCalculo;
import com.simulador.domain.Simulacao;
import com.simulador.dto.SimulacaoRequestDTO;
import com.simulador.repository.SimulacaoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@ApplicationScoped
public class SimulacaoService {

    private static final int SCALE = 2;
    private static final BigDecimal CEM = new BigDecimal("100");

    private final SimulacaoRepository simulacaoRepository;

    public SimulacaoService(SimulacaoRepository simulacaoRepository) {
        this.simulacaoRepository = simulacaoRepository;
    }

    @Transactional
    public Simulacao criarSimulacao(SimulacaoRequestDTO requestDTO) {
        Simulacao simulacao = new Simulacao();
        simulacao.setValorInicial(requestDTO.getValorInicial());
        simulacao.setTaxaJurosMensal(requestDTO.getTaxaJurosMensal());
        simulacao.setPrazoMeses(requestDTO.getPrazoMeses());
        simulacao.setCriadoEm(LocalDateTime.now());

        BigDecimal saldoAtual = requestDTO.getValorInicial().setScale(SCALE, RoundingMode.HALF_EVEN);
        BigDecimal taxaMensalDecimal = requestDTO.getTaxaJurosMensal().divide(CEM, 10, RoundingMode.HALF_EVEN);

        for (int mes = 1; mes <= requestDTO.getPrazoMeses(); mes++) {
            BigDecimal saldoInicial = saldoAtual.setScale(SCALE, RoundingMode.HALF_EVEN);
            BigDecimal valorJuros = saldoInicial.multiply(taxaMensalDecimal).setScale(SCALE, RoundingMode.HALF_EVEN);
            BigDecimal saldoFinal = saldoInicial.add(valorJuros).setScale(SCALE, RoundingMode.HALF_EVEN);

            MemoriaCalculo item = new MemoriaCalculo();
            item.setMes(mes);
            item.setSaldoInicial(saldoInicial);
            item.setValorJuros(valorJuros);
            item.setSaldoFinal(saldoFinal);
            simulacao.adicionarMemoria(item);

            saldoAtual = saldoFinal;
        }

        simulacao.setValorTotalFinal(saldoAtual.setScale(SCALE, RoundingMode.HALF_EVEN));
        simulacao.setValorTotalJuros(
                simulacao.getValorTotalFinal()
                        .subtract(requestDTO.getValorInicial())
                        .setScale(SCALE, RoundingMode.HALF_EVEN)
        );

        simulacaoRepository.persistAndFlush(simulacao);
        return simulacao;
    }

    public Simulacao buscarPorIdOuFalhar(Long id) {
        return simulacaoRepository.findByIdOptional(id)
                .orElseThrow(() -> new NotFoundException("Simulacao nao encontrada"));
    }
}

