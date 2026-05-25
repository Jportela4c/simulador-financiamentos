package com.simulador.service;

import com.simulador.domain.MemoriaCalculo;
import com.simulador.domain.Simulacao;
import com.simulador.dto.SimulacaoRequestDTO;
import com.simulador.repository.SimulacaoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Instant;
import java.util.Optional;

import org.jboss.logging.Logger;

@ApplicationScoped
public class SimulacaoService {

    private static final Logger LOG = Logger.getLogger(SimulacaoService.class);
    private static final int SCALE = 2;
    private static final BigDecimal CEM = new BigDecimal("100");

    private final SimulacaoRepository simulacaoRepository;
    private final Clock clock;

    public SimulacaoService(SimulacaoRepository simulacaoRepository, Clock clock) {
        this.simulacaoRepository = simulacaoRepository;
        this.clock = clock;
    }

    @Transactional
    public Simulacao criarSimulacao(SimulacaoRequestDTO requestDTO) {
        LOG.infof(
                "Iniciando criacao de simulacao: valorInicial=%s, taxaJurosMensal=%s, prazoMeses=%d",
                requestDTO.getValorInicial(), requestDTO.getTaxaJurosMensal(), requestDTO.getPrazoMeses()
        );

        BigDecimal valorInicialNormalizado = requestDTO.getValorInicial().setScale(SCALE, RoundingMode.HALF_EVEN);

        Simulacao simulacao = new Simulacao();
        simulacao.setValorInicial(valorInicialNormalizado);
        simulacao.setTaxaJurosMensal(requestDTO.getTaxaJurosMensal());
        simulacao.setPrazoMeses(requestDTO.getPrazoMeses());
        simulacao.setCriadoEm(Instant.now(clock));

        BigDecimal saldoAtual = valorInicialNormalizado;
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
                        .subtract(valorInicialNormalizado)
                        .setScale(SCALE, RoundingMode.HALF_EVEN)
        );

        simulacaoRepository.persistAndFlush(simulacao);

        LOG.infof(
                "Simulacao criada: id=%d, valorInicial=%s, prazoMeses=%d, valorTotalFinal=%s, valorTotalJuros=%s",
                simulacao.getId(), simulacao.getValorInicial(), simulacao.getPrazoMeses(),
                simulacao.getValorTotalFinal(), simulacao.getValorTotalJuros()
        );

        return simulacao;
    }

    @Transactional(Transactional.TxType.SUPPORTS)
    public Optional<Simulacao> findById(Long id) {
        Optional<Simulacao> simulacao = simulacaoRepository.findByIdOptional(id);
        simulacao.ifPresentOrElse(
                item -> {
                    item.getMemoriaCalculo().size();
                    LOG.infof("Simulacao encontrada: id=%d", id);
                },
                () -> LOG.warnf("Simulacao nao encontrada: id=%d", id)
        );
        return simulacao;
    }
}
